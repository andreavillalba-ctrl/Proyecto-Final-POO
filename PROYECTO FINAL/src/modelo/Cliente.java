package modelo;

/**
 * Crea una clase para guardar los datos del cliente
 */
public class Cliente {

    /** Identificador unico del cliente. */
    private int id;

    /** Nombre completo del usuario. */
    private String nombre;


    /** Contrasena para iniciar sesion. */
    private String password;

    /** para determinar si tendra los permisos estra o no(futura parte del codigo) */
    private String rol;

    /**
     * Crea un cliente con todos sus datos.
     *
     * @param id       identificador unico
     * @param nombre   nombre completo
     * @param password contrasena para el login
     * @param rol      "cliente" o "gerente"
     */
    public Cliente(int id, String nombre, String password, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.password = password;
        this.rol = rol;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }


    public String getPassword() {
        return password;
    }

    public String getRol() {
        return rol;
    }
}
