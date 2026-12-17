package kz.kutuphane.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serial;
import java.io.Serializable;

/** Request to create or rename a shelf belonging to the current user. */
public class ShelfRequestDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Name of the shelf cannot be empty")
    @Size(max = 100, message = "Size of the name cannot exceed 100 symbols")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
