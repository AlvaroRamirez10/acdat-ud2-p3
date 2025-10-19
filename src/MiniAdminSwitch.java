import java.io.File;
import java.io.IOException;

 public class MiniAdminSwitch {

    public static void main(String[] args) {
        if (args.length < 3) {
            imprimirUso();
            return;
        }

        File base = new File(args[0]);
        if (!base.exists() || !base.isDirectory()) {
            System.err.println("La ruta base debe existir y ser un directorio.");
            return;
        }

        String operacion = args[1];

        try {
            switch (operacion) {
                case "borrar":
                    String rutaRel = args[2];
                    borrarSeguro(base, rutaRel); // TODO implementar
                    break;

                case "renombrar":
                    if (args.length < 4) {
                        System.err.println("Faltan <origenRel> <destinoRel>.");
                        return;
                    }
                    String origenRel = args[2];
                    String destinoRel = args[3];
                    renombrarSeguro(base, origenRel, destinoRel); // TODO implementar
                    break;

                case "permiso":
                    if (args.length < 5) {
                        System.err.println("Faltan <rutaRel> <permiso> <on|off>.");
                        return;
                    }
                    String ruta = args[2];
                    String permiso = args[3].toLowerCase();
                    String valor = args[4].toLowerCase();
                    boolean activar;

                    switch (valor) {
                        case "on":
                        case "true":
                            activar = true;
                            break;
                        case "off":
                        case "false":
                            activar = false;
                            break;
                        default:
                            System.err.println("El valor debe ser on|off o true|false.");
                            return;
                    }

                    cambiarPermiso(base, ruta, permiso, activar); // TODO implementar
                    break;

                default:
                    System.err.println("Operación no reconocida: " + operacion);
                    imprimirUso();
            }
        } catch (IOException e) {
            System.err.println("[main] IOException: " + e.getMessage());
        }
    }

    private static void imprimirUso() {
        System.err.println("Uso:");
        System.err.println("  java MiniAdminSwitch <rutaBase> borrar <rutaRel>");
        System.err.println("  java MiniAdminSwitch <rutaBase> renombrar <origenRel> <destinoRel>");
        System.err.println("  java MiniAdminSwitch <rutaBase> permiso <rutaRel> <lectura|escritura|ejecucion> <on|off>");
    }

    // TODO: borrarSeguro
    // 1. Crear File objetivo = new File(base, rutaRel)
    // 2. Si no existe -> lanzar IOException("No existe")
    // 3. Si es directorio:
    //    - listar contenido
    //    - si null -> lanzar IOException("No se pudo listar")
    //    - si tiene elementos -> lanzar IOException("Directorio no vacío")
    // 4. Intentar borrar con delete()
    //    - si true -> mostrar mensaje de éxito
    //    - si false -> lanzar IOException("No se pudo borrar")
    // 5. Capturar SecurityException y envolver en IOException
    // 6. finally -> mostrar mensaje "[borrar] Fin"

    private static void borrarSeguro(File base, String rutaRel) throws IOException {
        File objetivo = new File(base, rutaRel);
        try {
            if (!objetivo.exists()) {
                throw new IOException("No existe: " + objetivo.getPath());
            }
            if (objetivo.isDirectory()) {
                String[] contenido = objetivo.list();
                if (contenido == null) {
                    throw new IOException("No se pudo listar el contenido de: " + objetivo.getPath());
                }
                if (contenido.length > 0) {
                    throw new IOException("Directorio no vacío: " + objetivo.getPath());
                }
            }
            if (objetivo.delete()) {
                System.out.println("Borrado exitoso: " + objetivo.getPath());
            } else {
                throw new IOException("No se pudo borrar: " + objetivo.getPath());
            }
        } catch (SecurityException se) {
            throw new IOException("Fallo de seguridad al intentar borrar: " + objetivo.getPath(), se);
        } finally {
            System.out.println("[borrar] Fin");
        }
    }

    // TODO: renombrarSeguro
    // 1. Crear File origen y destino
    // 2. Si origen no existe -> mensaje de error
    // 3. Si destino existe -> mensaje de error
    // 4. Si el directorio padre del destino no existe -> mensaje de error
    // 5. Usar renameTo()
    //    - si true -> mensaje de éxito
    //    - si false -> mensaje de fallo
    // 6. Capturar SecurityException
    // 7. finally -> mensaje "[renombrar] Fin"
    private static void renombrarSeguro(File base, String origenRel, String destinoRel) {

        File origen = new File(base, origenRel);
        File destino = new File(base, destinoRel);

        try {
            if (!origen.exists()) {

                System.err.println("El archivo de origen no existe.");
                return;

            }

            if (destino.exists()) {

                System.err.println("El archivo de destino ya existe.");
                return;

            }

            File padreDestino = destino.getParentFile();

            if (padreDestino != null && !padreDestino.exists()) {

                System.err.println("El directorio padre del destino no existe.");
                return;

            }

            boolean exito = origen.renameTo(destino);

            if (exito) {

                System.out.println("Archivo renombrado con éxito.");

            } else {

                System.err.println("No se pudo renombrar el archivo.");
            }

        } catch (SecurityException se) {

            System.err.println("Error de seguridad: " + se.getMessage());

        } finally {

            System.out.println("[renombrar] Fin");
        }
    }


    // TODO: cambiarPermiso
    // 1. Crear File f = new File(base, rutaRel)
    // 2. Si no existe -> mensaje de error
    // 3. Usar switch(permiso):
    //    - lectura   -> setReadable(activar, false)
    //    - escritura -> setWritable(activar, false)
    //    - ejecucion -> setExecutable(activar, false)
    //    - otro -> mensaje "Permiso no válido"
    // 4. Mostrar resultado según boolean devuelto
    // 5. Capturar SecurityException
    // 6. finally -> mensaje "[permiso] Fin"
    private static void cambiarPermiso(File base, String rutaRel, String permiso, boolean activar) {
        File f = new File(base, rutaRel);

        if (!f.exists()) {
            System.err.println("El archivo o directorio no existe: " + rutaRel);
            System.err.println("[permiso] Fin");
            return;
        }
        try {
            switch (permiso) {
                case "lectura":
                    if (f.setReadable(activar, false)) {
                        if (activar) {
                            System.out.println("Permiso de lectura activado para " + rutaRel);
                        } else {
                            System.out.println("Permiso de lectura desactivado para " + rutaRel);
                        }
                    }else {
                        System.err.println("No se pudo cambiar el permiso de lectura para " + rutaRel);
                    }
                    break;
                case "escritura":
                    if (f.setWritable(activar, false)) {
                        System.out.println("Permiso de escritura " + (activar ? "activado" : "desactivado") + " para " + rutaRel);
                    } else {
                        System.err.println("No se pudo cambiar el permiso de escritura para " + rutaRel);
                    }
                    break;
                case "ejecucion":
                    if (f.setExecutable(activar, false)) {
                        System.out.println("Permiso de ejecucion " + (activar ? "activado" : "desactivado") + " para " + rutaRel);
                    } else {
                        System.err.println("No se pudo cambiar el permiso de ejecucion para " + rutaRel);
                    }
                    break;
                default:
                    System.err.println("Permiso no válido: " + permiso);
            }
        } catch (SecurityException se) {
            System.err.println("Error de seguridad al cambiar permisos: " + se.getMessage());
        } finally {
            System.out.println("[permiso] Fin");
        }

        // TODO implementar
        System.err.println("TODO cambiarPermiso (" + permiso + " -> " + (activar ? "on" : "off") + ")");
    }
 }

