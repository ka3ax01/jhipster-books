package kz.kutuphane.service.dto;

import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import kz.kutuphane.domain.enumeration.ReadingStatus;

public class LibraryEntryStatusDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull
    private ReadingStatus status;

    public ReadingStatus getStatus() {
        return status;
    }

    public void setStatus(ReadingStatus status) {
        this.status = status;
    }
}
