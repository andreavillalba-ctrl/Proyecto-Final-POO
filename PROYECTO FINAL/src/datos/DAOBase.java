package datos;

public abstract class DAOBase {

    /**
     * Ruta del archivo CSV. Es protegida y final: solo las clases hijas
     * pueden usarla y nadie puede cambiarla despues de crear el objeto.
     */
    protected final String ruta;

    /**
     * Constructor protegido: solo las clases hijas lo llaman con super(ruta).
     *
     * @param ruta ruta del archivo CSV
     */
    protected DAOBase(String ruta) {
        this.ruta = ruta;
    }

    public abstract void cargar();

    public abstract void guardar();

    /**
     * Revisa que el CSV exista y lee sus lineas. Si el archivo no existe
     * devuelve una lista vacia, sin error.
     *
     * @param tieneEncabezado true si la primera linea es un encabezado que se debe saltar
     * @return las lineas del archivo, sin lineas vacias
     */
    protected java.util.List<String> leerLineas(boolean tieneEncabezado) {
        java.util.List<String> lineas = new java.util.ArrayList<String>();
        java.io.File archivo = new java.io.File(ruta);
        if (!archivo.exists()) {
            return lineas;
        }
        try (java.io.BufferedReader lector =
                new java.io.BufferedReader(new java.io.FileReader(archivo))) {
            String linea;
            boolean primera = true;
            while ((linea = lector.readLine()) != null) {
                if (primera && tieneEncabezado) {
                    primera = false;
                    continue;
                }
                primera = false;
                if (!linea.trim().isEmpty()) {
                    lineas.add(linea);
                }
            }
        } catch (java.io.IOException e) {
            System.out.println("Error al leer " + ruta + ": " + e.getMessage());
        }
        return lineas;
    }

    /**
     * Edita el archivo: escribe el encabezado (si lo hay) y despues todas
     * las lineas, reemplazando el contenido anterior.
     *
     * @param encabezado primera linea del archivo, o null si no lleva encabezado
     * @param lineas lineas que se escriben en el archivo
     */
    protected void escribirLineas(String encabezado, java.util.List<String> lineas) {
        try (java.io.BufferedWriter escritor =
                new java.io.BufferedWriter(new java.io.FileWriter(ruta))) {
            if (encabezado != null) {
                escritor.write(encabezado);
                escritor.newLine();
            }
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
        } catch (java.io.IOException e) {
            System.out.println("Error al escribir " + ruta + ": " + e.getMessage());
        }
    }
}
