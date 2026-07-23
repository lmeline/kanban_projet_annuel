package fr.esgi.fx.kanban.presentation.task.servlets;

import fr.esgi.fx.kanban.application.task.ports.AttachmentStorage;
import fr.esgi.fx.kanban.application.task.services.AttachmentService;
import fr.esgi.fx.kanban.domain.shared.exceptions.IdentifierException;
import fr.esgi.fx.kanban.domain.task.exceptions.FileNameException;
import fr.esgi.fx.kanban.domain.task.exceptions.TaskException;
import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.TaskId;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import fr.esgi.fx.kanban.presentation.shared.exceptions.RequestValidationException;
import fr.esgi.fx.kanban.presentation.shared.servlets.BaseApiServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import jakarta.ws.rs.core.Response.Status;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "AddAttachmentServlet", value = "/api/tasks/add-attachment")
@MultipartConfig(
        fileSizeThreshold = 1 << 20,                // 1 MB on disk threshold
        maxFileSize       = 25L * 1024 * 1024,      // 25 MB per file
        maxRequestSize    = 26L * 1024 * 1024       // 26 MB whole request (slightly over to fit form fields)
)
public class AddAttachmentServlet extends BaseApiServlet {
    private AttachmentService service;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        service = (AttachmentService)
                getServletContext().getAttribute(AttachmentService.class.getSimpleName());
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String taskIdStr = req.getParameter("taskId");
        Part filePart = req.getPart("file");

        Map<String, String> errors = new HashMap<>();
        if (taskIdStr == null || taskIdStr.isBlank()) errors.put("taskId", "Le taskId est requis");
        if (filePart == null) errors.put("file", "Le fichier est requis");
        else if (filePart.getSubmittedFileName() == null || filePart.getSubmittedFileName().isBlank())
            errors.put("file", "Le nom du fichier est requis");
        if (!errors.isEmpty()) throw new RequestValidationException(errors);

        TaskId taskId = TaskId.fromString(taskIdStr);
        UserId authorId = UserId.fromString(getConnectedUser(req).id());
        String originalName = filePart.getSubmittedFileName();

        AttachmentId attachmentId;
        try (InputStream is = filePart.getInputStream()) {
            attachmentId = service.add(authorId, taskId, is, originalName);
        }

        sendSuccess(resp, Status.CREATED, Map.of("attachmentId", attachmentId.toString()));
    }

    @Override
    protected void handleException(HttpServletResponse resp, Exception e) {
        e.printStackTrace();
        switch (e) {
            case TaskException.NotFound ex     -> sendError(resp, Status.NOT_FOUND, ex.getMessage());
            case TaskException.Unauthorized ex -> sendError(resp, Status.FORBIDDEN, ex.getMessage());
            case FileNameException ex          -> sendError(resp, UNPROCESSABLE_ENTITY, ex.getMessage());
            case IdentifierException ex        -> sendError(resp, Status.BAD_REQUEST, ex.getMessage());
            case AttachmentStorage.Failure ex  -> sendError(resp, Status.INTERNAL_SERVER_ERROR, "Erreur de stockage du fichier");
            default -> super.handleException(resp, e);
        }
    }
}
