package modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "usuarios")
public class Usuario implements Serializable {

    @Id
    @Column(name = "USUARIO")
    private String usuario;
    @Column(name = "NOMBRE")
    private String nombre;
    @Column(name = "APELLIDOS")
    private String apellidos;
    @Column(name = "CALLE")
    private String calle;
    @Column(name = "NUMERO")
    private Integer numero;
    @Column(name = "CP")
    private String cp;
    @Column(name = "TELEFONO")
    private String telefono;
    @Column(name = "EMAIL")
    private String email;
    @Column(name = "PROVINCIA")
    private String provincia;
    @Column(name = "CLAVE")
    private String clave;

    @OneToMany(mappedBy = "usuario", fetch = FetchType.LAZY, cascade
            = CascadeType.ALL)
    private Set<Noticia> noticias = new HashSet<>();

    public Usuario() {
    }

    public Usuario(String usuario) {
        this.usuario = usuario;
    }
// Constructor sin las noticias: es el que usará el formulario de alta

    public Usuario(String usuario, String nombre, String apellidos, String calle,
            Integer numero, String cp, String telefono, String email,
            String provincia, String clave) {
        this.usuario = usuario;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.calle = calle;
        this.numero = numero;
        this.cp = cp;
        this.telefono = telefono;
        this.email = email;
        this.provincia = provincia;
        this.clave = clave;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public String getCp() {
        return cp;
    }

    public void setCp(String cp) {
        this.cp = cp;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public Set<Noticia> getNoticias() {
        return noticias;
    }

    public void setNoticias(Set<Noticia> noticias) {
        this.noticias
                = noticias;
    }
// Mantienen sincronizados los dos lados de la relación

    public void addNoticia(Noticia noticia) {
        noticias.add(noticia);
        noticia.setUsuario(this);
    }

    public void removeNoticia(Noticia noticia) {
        noticias.remove(noticia);
        noticia.setUsuario(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario otro)) {
            return false;
        }
        return usuario != null && usuario.equals(otro.getUsuario());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(usuario);
    }

    @Override
    public String toString() {
        return usuario; // es lo que mostrarán listas y desplegables
    }
}
