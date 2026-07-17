import { apiGet, apiPut, ApiError } from "../../core/api.js";
import { toastSuccess, toastError } from "../../core/toast.js";


document.addEventListener("DOMContentLoaded", async () => {


    const params = new URLSearchParams(window.location.search);

    const categoriaId = params.get("id");


    if (!categoriaId) {


        toastError(
            "No se recibió la categoría a editar."
        );

        return;


    }



    document.getElementById("categoriaId").value =
        categoriaId;



    await cargarCategoria(categoriaId);



    document
        .getElementById("saveButton")
        .addEventListener(
            "click",
            actualizarCategoria
        );


});



async function cargarCategoria(id) {


    try {


        const categoria =
            await apiGet(
                `/api/catalogos/categorias/${id}`
            );



        document.getElementById("nombre").value =
            categoria.nombre || "";



        document.getElementById("descripcion").value =
            categoria.descripcion || "";



    } catch (error) {


        toastError(
            "No se pudo cargar la categoría."
        );


    }


}



async function actualizarCategoria() {


    const categoria = {


        categoriaId:
            parseInt(
                document
                    .getElementById("categoriaId")
                    .value
            ),



        nombre:
            document
                .getElementById("nombre")
                .value
                .trim(),



        descripcion:
            document
                .getElementById("descripcion")
                .value
                .trim()


    };



    if (!categoria.nombre) {


        toastError(
            "Ingrese el nombre de la categoría."
        );


        return;


    }



    try {



        await apiPut(
            "/api/catalogos/categorias",
            categoria
        );



        toastSuccess(
            "Categoría actualizada correctamente."
        );



        setTimeout(() => {


            window.location.href =
                "index.jsp";


        }, 700);



    } catch (error) {


        if (error instanceof ApiError) {


            toastError(
                error.message
            );


        } else {


            toastError(
                "No se pudo actualizar la categoría."
            );


        }


    }


}
