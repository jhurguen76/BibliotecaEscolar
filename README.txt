====================================================================
SISTEMA DE GESTIÓN DE BIBLIOTECA ESCOLAR - PROGRAMACIÓN II (UCB)
====================================================================
Integrantes:
  - Chanez Aranibar Jhurguen Carlos
  - Cortez Peña Jhair Anderson

Arquitectura de 3 Capas:
  - src/Datos/        -> Conexión JDBC (dConexion), DAOs y persistencia TXT/Binaria
  - src/Logica/       -> 14 clases/interfaces fieles al Diagrama UML
  - src/Presentacion/ -> Interfaces gráficas en Java Swing (botones separados)

INSTRUCCIONES DE EJECUCIÓN EN ECLIPSE + XAMPP/MYSQL:
1. Inicie MySQL desde XAMPP (puerto 3306, usuario: root, clave vacía).
   Si usa otra contraseña, ajústela en src/Datos/dConexion.java.
2. Ejecute el script sql/db_biblioteca_escolar.sql en MySQL Workbench,
   DBeaver o phpMyAdmin para crear la base de datos y los datos de prueba.
3. En Eclipse IDE:
   File -> Import -> General -> Existing Projects into Workspace ->
   seleccione la carpeta BibliotecaEscolar -> Finish.
4. Verifique que adds/mysql-connector-j-26.10.0.jar figure en Referenced Libraries.
5. Ejecute src/Presentacion/pInicio.java (Click derecho -> Run As -> Java Application).
