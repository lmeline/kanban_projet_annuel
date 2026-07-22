package fr.esgi.fx.kanban.configuration;


import fr.esgi.fx.kanban.application.board.commands.*;
import fr.esgi.fx.kanban.application.board.queries.RetrieveBoardQueryHandler;
import fr.esgi.fx.kanban.application.board.queries.RetrieveUserBoardsQueryHandler;
import fr.esgi.fx.kanban.application.task.commands.AddCommentCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.ChangeAssignmentCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.ChangePriorityCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.ChangeTaskTypeCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.CreateTaskCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.DeleteTaskCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.EditCommentCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.EditContentCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.MoveTaskCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.RemoveCommentCommandHandler;
import fr.esgi.fx.kanban.application.task.commands.RenameTaskCommandHandler;
import fr.esgi.fx.kanban.application.task.services.AttachmentService;
import fr.esgi.fx.kanban.infrastructure.task.adapters.FilesystemAttachmentStorage;
import fr.esgi.fx.kanban.application.task.queries.RetrieveBoardTasksQueryHandler;
import fr.esgi.fx.kanban.application.task.queries.RetrieveTaskQueryHandler;
import fr.esgi.fx.kanban.application.task.queries.RetrieveUserTasksQueryHandler;
import fr.esgi.fx.kanban.application.user.commands.UserChangePasswordCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.UserDeleteAccountCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.UserLoginCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.UserRegisterCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.UserUpdateInfosCommandHandler;

import fr.esgi.fx.kanban.application.user.queries.RetrieveUserQueryHandler;
import fr.esgi.fx.kanban.application.user.queries.SearchUsersQueryHandler;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.infrastructure.board.persistence.H2BoardQueryRepository;
import fr.esgi.fx.kanban.infrastructure.board.persistence.H2BoardRepository;
import fr.esgi.fx.kanban.application.purchase.commands.ConfirmBoardPurchaseCommandHandler;
import fr.esgi.fx.kanban.application.purchase.commands.InitiateBoardPurchaseCommandHandler;
import fr.esgi.fx.kanban.application.purchase.listeners.BoardPurchaseConfirmedListener;
import fr.esgi.fx.kanban.domain.purchase.ports.BoardPurchaseRepository;
import fr.esgi.fx.kanban.application.purchase.ports.CheckoutGateway;
import fr.esgi.fx.kanban.infrastructure.purchase.adapters.StripeCheckoutGateway;
import fr.esgi.fx.kanban.infrastructure.purchase.config.StripeConfig;
import fr.esgi.fx.kanban.infrastructure.purchase.persistence.H2BoardPurchaseRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.fx.kanban.application.shared.ports.EmailSender;
import fr.esgi.fx.kanban.application.shared.ports.EmailTemplateRenderer;
import fr.esgi.fx.kanban.application.task.listeners.TaskAssignedListener;
import fr.esgi.fx.kanban.infrastructure.shared.adapters.CommonsEmailSender;
import fr.esgi.fx.kanban.infrastructure.shared.adapters.ThymeleafEmailTemplateRenderer;
import fr.esgi.fx.kanban.infrastructure.shared.config.H2DatabaseConfig;
import fr.esgi.fx.kanban.infrastructure.shared.config.SmtpConfig;
import fr.esgi.fx.kanban.infrastructure.shared.config.JdbcTemplate;
import fr.esgi.fx.kanban.infrastructure.shared.outbox.OutboxDispatcher;
import fr.esgi.fx.kanban.infrastructure.shared.outbox.OutboxWriter;
import fr.esgi.fx.kanban.infrastructure.shared.outbox.ScheduledOutboxCleaner;
import fr.esgi.fx.kanban.infrastructure.shared.outbox.ScheduledOutboxWorker;
import fr.esgi.fx.kanban.infrastructure.task.persistence.H2TaskQueryRepository;
import fr.esgi.fx.kanban.infrastructure.task.persistence.H2TaskRepository;
import fr.esgi.fx.kanban.infrastructure.user.adapters.BcryptPasswordHasher;
import fr.esgi.fx.kanban.infrastructure.user.persistence.H2UserRepository;
import fr.esgi.fx.kanban.infrastructure.user.persistence.H2UserQueryRepository;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.util.List;

@WebListener
public class AppContext implements ServletContextListener {

    private ScheduledOutboxWorker outboxWorker;
    private ScheduledOutboxCleaner outboxCleaner;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DataSource pool = H2DatabaseConfig.getPool();
            JdbcTemplate jdbcTemplate = new JdbcTemplate(pool);
            System.out.println("✅ Pool OK");

            ObjectMapper objectMapper = new ObjectMapper();
            OutboxWriter outboxWriter = new OutboxWriter(jdbcTemplate, objectMapper);

            H2UserRepository userWriteRepository = new H2UserRepository(jdbcTemplate);
            H2UserQueryRepository userQueryRepository = new H2UserQueryRepository(jdbcTemplate);
            System.out.println("✅ User Repos OK");

            H2TaskQueryRepository taskQueryRepository = new H2TaskQueryRepository(jdbcTemplate);
            H2TaskRepository taskWriteRepository = new H2TaskRepository(jdbcTemplate, outboxWriter);
            System.out.println("✅ Task Repos OK");

            H2BoardQueryRepository boardQueryRepository = new H2BoardQueryRepository(jdbcTemplate);
            H2BoardRepository boardWriteRepository = new H2BoardRepository(jdbcTemplate);

            CreateBoardCommandHandler createBoardCommandHandler = new CreateBoardCommandHandler(boardWriteRepository);
            BoardPurchaseConfirmedListener boardPurchaseConfirmedListener = new BoardPurchaseConfirmedListener(createBoardCommandHandler);

            EmailSender emailSender = new CommonsEmailSender(SmtpConfig.fromProperties());
            EmailTemplateRenderer emailTemplateRenderer = new ThymeleafEmailTemplateRenderer();
            TaskAssignedListener taskAssignedListener = new TaskAssignedListener(userQueryRepository, taskQueryRepository, emailSender, emailTemplateRenderer);
            OutboxDispatcher outboxDispatcher = new OutboxDispatcher(objectMapper, taskAssignedListener, boardPurchaseConfirmedListener);
            outboxWorker = new ScheduledOutboxWorker(jdbcTemplate, outboxDispatcher);
            outboxWorker.start();
            outboxCleaner = new ScheduledOutboxCleaner(jdbcTemplate);
            outboxCleaner.start();

            StripeConfig stripeConfig = StripeConfig.fromProperties();
            CheckoutGateway checkoutGateway = new StripeCheckoutGateway(
                    stripeConfig.secretKey(), stripeConfig.boardPriceId(),
                    stripeConfig.successUrl(), stripeConfig.cancelUrl());
            BoardPurchaseRepository boardPurchaseRepository = new H2BoardPurchaseRepository(jdbcTemplate, outboxWriter);
            ConfirmBoardPurchaseCommandHandler confirmBoardPurchaseCommandHandler =
                    new ConfirmBoardPurchaseCommandHandler(boardPurchaseRepository);
            InitiateBoardPurchaseCommandHandler initiateBoardPurchaseCommandHandler =
                    new InitiateBoardPurchaseCommandHandler(boardPurchaseRepository, checkoutGateway, userQueryRepository);

            Path uploadsDir = Path.of(System.getProperty("user.home"), "kanban-uploads");
            FilesystemAttachmentStorage attachmentStorage = new FilesystemAttachmentStorage(uploadsDir);
            AttachmentService attachmentService = new AttachmentService(
                    attachmentStorage, taskWriteRepository, boardWriteRepository);
            System.out.println("✅ Attachment service OK (uploads: " + uploadsDir + ")");

            PasswordHasher passwordHasher = new BcryptPasswordHasher();

            // -------------------
            // User Context Loads
            // -------------------
            addToContext(sce, List.of(
                // Commands
                new UserRegisterCommandHandler(userWriteRepository, passwordHasher),
                new UserLoginCommandHandler(passwordHasher, userWriteRepository),
                new UserUpdateInfosCommandHandler(userWriteRepository),
                new UserChangePasswordCommandHandler(userWriteRepository, passwordHasher),
                new UserDeleteAccountCommandHandler(userWriteRepository, boardWriteRepository),

                // Queries
                new RetrieveUserQueryHandler(userQueryRepository),
                new SearchUsersQueryHandler(userQueryRepository)
            ));
            System.out.println("✅ User Context OK");

            addToContext(sce, List.of(
                    // Commands
                    new AddTaskTypeCommandHandler(boardWriteRepository),
                    new RemoveTaskTypeCommandHandler(boardWriteRepository, taskWriteRepository),
                    new UpdateBoardInfosCommandHandler(boardWriteRepository),
                    new UpdateTaskTypeInfosCommandHandler(boardWriteRepository),
                    new UpdateColumnInfosCommandHandler(boardWriteRepository),
                    new AddColumnCommandHandler(boardWriteRepository),
                    new RemoveColumnCommandHandler(boardWriteRepository, taskWriteRepository),
                    new RearrangeColumnsCommandHandler(boardWriteRepository),
                    new AddMemberCommandHandler(boardWriteRepository, userWriteRepository),
                    new ChangeMemberRoleCommandHandler(boardWriteRepository),
                    new RemoveMemberCommandHandler(boardWriteRepository, taskWriteRepository),
                    // Queries
                    new RetrieveUserBoardsQueryHandler(boardQueryRepository),
                    new RetrieveBoardQueryHandler(boardQueryRepository)
            ));
            System.out.println("✅ Board Context OK");

            addToContext(sce, List.of(
                    // Commands
                    new CreateTaskCommandHandler(taskWriteRepository, boardWriteRepository, boardWriteRepository),
                    new RenameTaskCommandHandler(taskWriteRepository, boardWriteRepository),
                    new ChangeTaskTypeCommandHandler(taskWriteRepository, boardWriteRepository, boardWriteRepository),
                    new ChangePriorityCommandHandler(taskWriteRepository, boardWriteRepository),
                    new EditContentCommandHandler(taskWriteRepository, boardWriteRepository),
                    new AddCommentCommandHandler(taskWriteRepository),
                    new EditCommentCommandHandler(taskWriteRepository),
                    new RemoveCommentCommandHandler(taskWriteRepository),
                    new DeleteTaskCommandHandler(taskWriteRepository, boardWriteRepository),
                    new MoveTaskCommandHandler(taskWriteRepository, boardWriteRepository, boardWriteRepository, taskWriteRepository),
                    new ChangeAssignmentCommandHandler(taskWriteRepository, boardWriteRepository),
                    // Services
                    attachmentService,
                    // Queries
                    new RetrieveBoardTasksQueryHandler(taskQueryRepository),
                    new RetrieveTaskQueryHandler(taskQueryRepository),
                    new RetrieveUserTasksQueryHandler(taskQueryRepository)
            ));
            System.out.println("✅ Task Context OK");

            addToContext(sce, List.of(
                    initiateBoardPurchaseCommandHandler,
                    confirmBoardPurchaseCommandHandler
            ));
            System.out.println("✅ Purchase Context OK");


        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("App init failed", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (outboxWorker != null) outboxWorker.stop();
        if (outboxCleaner != null) outboxCleaner.stop();
        H2DatabaseConfig.close();
        ServletContextListener.super.contextDestroyed(sce);
    }

    private void addToContext(ServletContextEvent sce, List<Object> handlers) {
        handlers.forEach((handler) -> {
            sce.getServletContext().setAttribute(
                    handler.getClass().getSimpleName(),
                    handler
            );
        });
    }
}
