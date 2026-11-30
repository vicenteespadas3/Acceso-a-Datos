package modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity 

@Table(name = "noticias")
public class Noticia implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USUARIO", nullable = true)
    private Usuario usuario;
    @Column(name = "TITULAR")
    private String titular;
    @Column(name = "TEXTO")
    private String texto;
    @Column(name = "FECHA")
    private LocalDateTime fecha;

    public Noticia() {
    }

    public Noticia(Usuario usuario, String titular, String texto,
            LocalDateTime fecha) {
        this.usuario = usuario;
        this.titular = titular;
        this.texto = texto;
        this.fecha = fecha;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Noticia otra)) {
            return false;
        }
        return id != null && id.equals(otra.getId());
    }

@Override
    public int hashCode() {
        return Noticia.class.hashCode(); // estable aunque el id aún no exista
    }
}
