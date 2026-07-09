package security;

/**
 * Nombres de permisos esperados en la tabla Permisos.Nombre.
 *
 * La base de datos sigue siendo la fuente real de autorizacion. Estas constantes
 * solo evitan strings duplicados o mal escritos en los controladores.
 */
public final class Permisos {

    public static final String PRODUCTOS_LISTAR = "productos.listar";
    public static final String PRODUCTOS_VER = "productos.ver";
    public static final String PRODUCTOS_CREAR = "productos.crear";
    public static final String PRODUCTOS_EDITAR = "productos.editar";
    public static final String PRODUCTOS_ELIMINAR = "productos.eliminar";
    public static final String PRODUCTOS_ACTIVAR = "productos.activar";
    public static final String PRODUCTOS_DESACTIVAR = "productos.desactivar";

    public static final String CATEGORIAS_LISTAR = "categorias.listar";
    public static final String CATEGORIAS_CREAR = "categorias.crear";
    public static final String CATEGORIAS_EDITAR = "categorias.editar";
    public static final String CATEGORIAS_ELIMINAR = "categorias.eliminar";
    public static final String CATEGORIAS_ACTIVAR = "categorias.activar";
    public static final String CATEGORIAS_DESACTIVAR = "categorias.desactivar";

    public static final String UNIDADES_LISTAR = "unidades.listar";
    public static final String UNIDADES_CREAR = "unidades.crear";
    public static final String UNIDADES_EDITAR = "unidades.editar";
    public static final String UNIDADES_ELIMINAR = "unidades.eliminar";
    public static final String UNIDADES_ACTIVAR = "unidades.activar";
    public static final String UNIDADES_DESACTIVAR = "unidades.desactivar";

    public static final String PRECIOS_LISTAR = "precios.listar";
    public static final String PRECIOS_CREAR = "precios.crear";
    public static final String PRECIOS_EDITAR = "precios.editar";
    public static final String PRECIOS_ELIMINAR = "precios.eliminar";
    public static final String PRECIOS_ACTIVAR = "precios.activar";
    public static final String PRECIOS_DESACTIVAR = "precios.desactivar";

    public static final String VENTAS_LISTAR = "ventas.listar";
    public static final String VENTAS_CREAR = "ventas.crear";
    public static final String VENTAS_VER = "ventas.ver";
    public static final String VENTAS_DETALLE = "ventas.detalle";
    public static final String VENTAS_ANULAR = "ventas.anular";
    public static final String VENTAS_CAJA_CREAR = "ventas.caja.crear";

    public static final String CAJA_ABRIR = "caja.abrir";
    public static final String CAJA_CERRAR = "caja.cerrar";
    public static final String CAJA_MOVIMIENTOS_CREAR = "caja.movimientos.crear";
    public static final String CAJA_REPORTES_LISTAR = "caja.reportes.listar";

    public static final String CLIENTES_LISTAR = "clientes.listar";
    public static final String CLIENTES_CREAR = "clientes.crear";
    public static final String CLIENTES_EDITAR = "clientes.editar";
    public static final String CLIENTES_ELIMINAR = "clientes.eliminar";
    public static final String CLIENTES_ACTIVAR = "clientes.activar";
    public static final String CLIENTES_DESACTIVAR = "clientes.desactivar";

    public static final String USUARIOS_LISTAR = "usuarios.listar";
    public static final String USUARIOS_CREAR = "usuarios.crear";
    public static final String USUARIOS_EDITAR = "usuarios.editar";
    public static final String USUARIOS_ELIMINAR = "usuarios.eliminar";
    public static final String USUARIOS_ROLES = "usuarios.roles";
    public static final String USUARIOS_PERMISOS = "usuarios.permisos";

    public static final String REPORTES_VENTAS = "reportes.ventas";
    public static final String REPORTES_PRODUCTOS = "reportes.productos";
    public static final String REPORTES_CLIENTES = "reportes.clientes";
    public static final String REPORTES_LISTAR = "reportes.listar";
    public static final String REPORTES_CREAR = "reportes.crear";
    public static final String REPORTES_EDITAR = "reportes.editar";

    public static final String TRABAJADORES_LISTAR = "trabajadores.listar";
    public static final String TRABAJADORES_CREAR = "trabajadores.crear";
    public static final String TRABAJADORES_EDITAR = "trabajadores.editar";
    public static final String TRABAJADORES_ELIMINAR = "trabajadores.eliminar";
    public static final String TRABAJADORES_ACTIVAR = "trabajadores.activar";
    public static final String TRABAJADORES_DESACTIVAR = "trabajadores.desactivar";

    public static final String PERMISOS_LISTAR = "permisos.listar";
    public static final String PERMISOS_CREAR = "permisos.crear";
    public static final String PERMISOS_EDITAR = "permisos.editar";
    public static final String PERMISOS_ELIMINAR = "permisos.eliminar";
    public static final String PERMISOS_ACTIVAR = "permisos.activar";
    public static final String PERMISOS_DESACTIVAR = "permisos.desactivar";

    public static final String SURTIDOS_LISTAR = "surtidos.listar";
    public static final String SURTIDOS_CREAR = "surtidos.crear";
    public static final String SURTIDOS_EDITAR = "surtidos.editar";
    public static final String SURTIDOS_ELIMINAR = "surtidos.eliminar";
    public static final String SURTIDOS_ACTIVAR = "surtidos.activar";
    public static final String SURTIDOS_DESACTIVAR = "surtidos.desactivar";

    public static final String ROLES_LISTAR = "roles.listar";
    public static final String ROLES_CREAR = "roles.crear";
    public static final String ROLES_EDITAR = "roles.editar";
    public static final String ROLES_ELIMINAR = "roles.eliminar";
    public static final String ROLES_ACTIVAR = "roles.activar";
    public static final String ROLES_DESACTIVAR = "roles.desactivar";

    private Permisos() {
    }
}
