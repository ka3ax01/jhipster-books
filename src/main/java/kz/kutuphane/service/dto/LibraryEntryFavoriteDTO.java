package kz.kutuphane.service.dto;

import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;

/** Request to update the favorite flag of a library entry. */
public class LibraryEntryFavoriteDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull
    private Boolean favorite;

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }
}
