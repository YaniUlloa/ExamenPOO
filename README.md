[leeme_txt_resonancia_audio.txt](https://github.com/user-attachments/files/35779935/leeme_txt_resonancia_audio.txt)
RESONANCIA AUDIO - PROYECTO 
===============================

Ejecución: clase proyecto.resonanciaaudio.Launcher (o mvn javafx:run).
La aplicación inicia cargando los artículos desde la base de datos mediante
ArticuloRepository / ArticuloJdbcDAO y muestra el listado, registro,
actualización de estado, eliminación y detalle de cada artículo.


ESTRUCTURA
----------
proyecto.resonanciaaudio
  Launcher, App                 Inicio de la aplicación JavaFX.
  modelo/                       Articulo, Instrumento, EquipoSonido, Garantizable.
  dao/                          ArticuloDAO, ArticuloJdbcDAO y PersistenciaException.
  repository/                   ArticuloRepository (reglas de negocio y acceso a datos).
  conexion/ConexionBD           Gestión de conexión JDBC a la base de datos.
  controller/                   MainController y DetalleController.
resources/proyecto/resonanciaaudio
  Main-view.fxml                Vista principal de gestión de artículos.
  Detalle-view.fxml             Vista secundaria de detalle de artículo.
pom.xml                         Configuración Maven, JavaFX y conector JDBC.
scripts/                        resonancia_mysql.sql y MER_resonancia_audio.png.


MODELO
------
Articulo (abstracta)
  int getId() / void setId(int id)              0 mientras no está almacenado.
  String getCodigo() / setCodigo(String)        Obligatorio, máximo 80 caracteres.
  String getMarca() / setMarca(String)          Obligatorio.
  int getPrecioBase() / setPrecioBase(int)      Entre 1.000 y 2.000.000.
  String getEstado() / setEstado(String)        Cotizado, Pagado o Entregado.
  String getTipo()                              "Instrumento" o "Equipo de sonido".
  int calcularPrecioFinal()                     Precio final de venta, en pesos.
  Los set lanzan IllegalArgumentException con un mensaje si el dato es inválido.

Instrumento extends Articulo implements Garantizable
  Instrumento(String codigo, String marca, int precioBase, String estado, int cuerdasOTeclas, boolean incluyeEstuche)
  int getCuerdasOTeclas() / setCuerdasOTeclas(int)  Entre 4 y 88.
  boolean isIncluyeEstuche() / setIncluyeEstuche(boolean)
  int mesesDeGarantia()                          Retorna 6 meses.
  int calcularPrecioFinal()                     Precio base + $15.000 por puesta a punto;
                                                +$10.000 si incluye estuche.

EquipoSonido extends Articulo implements Garantizable
  EquipoSonido(String codigo, String marca, int precioBase, String estado, int potenciaWatts, int canales)
  int getPotenciaWatts() / setPotenciaWatts(int)  Entre 10 y 5.000.
  int getCanales() / setCanales(int)              Entre 1 y 16.
  int mesesDeGarantia()                          Retorna 12 meses.
  int calcularPrecioFinal()                     Precio base + $20.000 por instalación;
                                                +$5.000 por cada canal.

Garantizable (interfaz)
  int mesesDeGarantia()


ACCESO A DATOS Y CAPAS
---------------------
ArticuloDAO (interfaz)
  List<Articulo> obtenerTodos()  Todos los registros, cada uno como Instrumento o
                             EquipoSonido, con todos sus datos y su id.
  void insertar(Articulo x)      Guarda un registro nuevo (el id lo genera la BD).
  void actualizar(Articulo x)    Modifica el registro con el mismo id.
  void eliminar(int id)          Elimina el registro con ese id.
  Todas lanzan PersistenciaException si la operación no puede completarse.

ArticuloJdbcDAO implements ArticuloDAO
  Implementación JDBC conectada a MySQL mediante ConexionBD y catálogo tipo_articulo.

ArticuloRepository
  Coordina las operaciones del DAO y aplica reglas de negocio y flujo de estados
  (Cotizado -> Pagado -> Entregado).

PersistenciaException(String mensaje)
PersistenciaException(String mensaje, Throwable causa)
  Excepción de persistencia manejada en la capa de datos y controladores.

ConexionBD
  static Connection getConnection() throws SQLException
  Entrega una conexión abierta con los datos de conexión a la base de datos.
  Quien la utiliza debe cerrarla.
