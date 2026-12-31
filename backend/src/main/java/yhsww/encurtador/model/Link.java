package yhsww.encurtador.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "link")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Link {

    @Id
    @Column(length = 10)
    private String codigo;

    @Column(name = "url_original", nullable = false, columnDefinition = "text")
    private String urlOriginal;

    @Column(name = "usuario_id")
    private Long usuarioId;

    public Link(String codigo, String urlOriginal) {
        this(codigo, urlOriginal, null);
    }
}