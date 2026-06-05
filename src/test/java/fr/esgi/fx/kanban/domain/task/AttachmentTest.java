package fr.esgi.fx.kanban.domain.task;

import fr.esgi.fx.kanban.domain.task.valueobjects.AttachmentId;
import fr.esgi.fx.kanban.domain.task.valueobjects.FileName;
import fr.esgi.fx.kanban.domain.user.valueobjects.UserId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentTest {

    @Test
    void it_should_create_an_attachment() {
        AttachmentId id = AttachmentId.generate();
        String filepath = "storage/abc.pdf";
        FileName fileName = FileName.fromString("document.pdf");
        UserId uploadedById = UserId.generate();

        Attachment attachment = Attachment.create(id, filepath, fileName, uploadedById);

        assertEquals(id, attachment.id());
        assertEquals(filepath, attachment.filepath());
        assertEquals(fileName, attachment.fileName());
        assertEquals(uploadedById, attachment.uploadedById());
    }

    @Test
    void it_should_restore_an_attachment() {
        AttachmentId id = AttachmentId.generate();
        String filepath = "storage/abc.pdf";
        FileName fileName = FileName.fromString("document.pdf");
        UserId uploadedById = UserId.generate();

        Attachment attachment = Attachment.restore(id, filepath, fileName, uploadedById);

        assertEquals(id, attachment.id());
        assertEquals(filepath, attachment.filepath());
        assertEquals(fileName, attachment.fileName());
        assertEquals(uploadedById, attachment.uploadedById());
    }

    @Test
    void it_should_be_equal_to_another_attachment_with_same_id() {
        AttachmentId id = AttachmentId.generate();
        Attachment a1 = Attachment.create(id, "p1", FileName.fromString("f1"), UserId.generate());
        Attachment a2 = Attachment.create(id, "p2", FileName.fromString("f2"), UserId.generate());

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    void it_should_not_be_equal_to_another_attachment_with_different_id() {
        Attachment a1 = Attachment.create(AttachmentId.generate(), "p", FileName.fromString("f"), UserId.generate());
        Attachment a2 = Attachment.create(AttachmentId.generate(), "p", FileName.fromString("f"), UserId.generate());

        assertNotEquals(a1, a2);
    }
}
