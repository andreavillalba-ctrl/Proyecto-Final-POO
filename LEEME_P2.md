# Parte del Participante 2 (Libreria financiera + operaciones bancarias)

## Donde poner los archivos
Copia TODO este contenido a la RAIZ de tu repo (junto a Main.java, BaseDeDatos.java, etc.).
La carpeta `motoramortizacion/` es la libreria independiente (paquete propio).

## IMPORTANTE: arregla 2 nombres en tu repo
En GitHub tus archivos `Cuenta` y `Clientes` no tienen extension y `Clientes`
contiene la clase `Cliente`. Java los necesita asi:
- `Cuenta`   -> `Cuenta.java`
- `Clientes` -> `Cliente.java`   (el archivo debe llamarse como la clase publica)

## Compilar y generar el .jar (desde la raiz del repo)
    mkdir out
    javac -d out motoramortizacion/*.java
    jar cf MotorAmortizacion.jar -C out .
    javac -cp MotorAmortizacion.jar *.java
    java  -cp MotorAmortizacion.jar:. PruebaP2        (en Windows: usa ; en vez de :)

## Como se usa (para el controlador del Participante 3)
    ServicioCuenta caja = new ServicioCuenta();
    ServicioPrestamo prestamos = new ServicioPrestamo(caja);
    caja.depositar(cuenta, 500);  caja.retirar(cuenta, 200);
    TablaAmortizacion t = prestamos.simular(12000, 12);       // mostrar tabla
    prestamos.aceptarPrestamo(cuenta, 12000, 12);             // boton Aceptar
    prestamos.registrarPago(idPrestamo, monto);               // gerente
Para persistencia: caja.getHistorial() y prestamos.getPrestamos() devuelven las listas;
cada Prestamo/Transaccion se guarda con toString() (separado por ;) y se lee con desdeTexto().
