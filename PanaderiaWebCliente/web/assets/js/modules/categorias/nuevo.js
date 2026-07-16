import { apiPost, ApiError } from "../../core/api.js";
import { toastSuccess, toastError } from "../../core/toast.js";


document.addEventListener("DOMContentLoaded", () => {


    document
        .getElementById("saveButton")
        .addEventListener("click", guardarCategoria);


});



async function guardarCategoria() {


    const categoria = {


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


        await apiPost(
            "/api/catalogos/categorias",
            categoria
        );



        toastSuccess(
            "Categoría registrada correctamente."
        );



        setTimeout(() => {


            window.location.href =
                "../categorias/";


        }, 700);



    } catch (error) {


        if (error instanceof ApiError) {


            toastError(error.message);


        } else {


            toastError(
                "No se pudo registrar la categoría."
            );


        }


    }


}