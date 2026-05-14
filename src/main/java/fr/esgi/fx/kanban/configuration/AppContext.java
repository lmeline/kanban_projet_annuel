package fr.esgi.fx.kanban.configuration;


import fr.esgi.fx.kanban.application.user.commands.userchangepassword.UserChangePasswordCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.userdeleteaccount.UserDeleteAccountCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.userlogin.UserLoginCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.userregister.UserRegisterCommandHandler;
import fr.esgi.fx.kanban.application.user.commands.userupdateinfos.UserUpdateInfosCommandHandler;

import fr.esgi.fx.kanban.application.user.queries.retrieveuser.RetrieveUserQueryHandler;
import fr.esgi.fx.kanban.domain.user.ports.PasswordHasher;
import fr.esgi.fx.kanban.infrastructure.shared.config.H2DatabaseConfig;
import fr.esgi.fx.kanban.infrastructure.user.adapters.BcryptPasswordHasher;
import fr.esgi.fx.kanban.infrastructure.user.repositories.commandrepostiory.H2UserRepository;
import fr.esgi.fx.kanban.infrastructure.user.repositories.queryrepository.H2UserQueryRepository;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import javax.sql.DataSource;
import java.util.List;

@WebListener
public class AppContext implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DataSource pool = H2DatabaseConfig.getPool();
            System.out.println("✅ Pool OK");

            H2UserRepository userWriteRepository = new H2UserRepository(pool);
            H2UserQueryRepository userQueryRepository = new H2UserQueryRepository(pool);
            System.out.println("✅ User Repos OK");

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
                new UserDeleteAccountCommandHandler(userWriteRepository),

                // Queries
                new RetrieveUserQueryHandler(userQueryRepository)
            ));
            System.out.println("✅ User Context OK");


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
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
