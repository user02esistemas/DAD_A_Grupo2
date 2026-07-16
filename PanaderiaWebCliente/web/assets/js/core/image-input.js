const MAX_IMAGE_BYTES = 2 * 1024 * 1024;

export function setupImageInput({ fileInputId, previewId, placeholderId, removeButtonId, onError }) {
    const fileInput = document.getElementById(fileInputId);
    const preview = document.getElementById(previewId);
    const placeholder = document.getElementById(placeholderId);
    const removeButton = document.getElementById(removeButtonId);
    let previewUrl = null;
    let selectedImage = null;
    let removed = false;

    if (!fileInput || !preview || !placeholder) {
        return null;
    }

    fileInput.addEventListener('change', () => {
        const file = fileInput.files && fileInput.files[0];
        if (!file) {
            return;
        }

        if (!file.type.startsWith('image/')) {
            clearFile();
            showError('Seleccione un archivo de imagen válido.');
            return;
        }

        if (file.size > MAX_IMAGE_BYTES) {
            clearFile();
            showError('La imagen debe tener un tamaño máximo de 2 MB.');
            return;
        }

        revokePreviewUrl();
        previewUrl = URL.createObjectURL(file);
        renderImagePreview(previewUrl, previewId, placeholderId);
        selectedImage = readAsDataUrl(file);
        removed = false;
    });

    if (removeButton) {
        removeButton.addEventListener('click', () => {
            clearFile();
            renderImagePreview('', previewId, placeholderId);
            removed = true;
        });
    }

    function clearFile() {
        fileInput.value = '';
        selectedImage = null;
        revokePreviewUrl();
    }

    function revokePreviewUrl() {
        if (previewUrl) {
            URL.revokeObjectURL(previewUrl);
            previewUrl = null;
        }
    }

    function showError(message) {
        if (onError) {
            onError(message);
        }
    }

    return {
        async getSelectedImage() {
            return selectedImage ? await selectedImage : null;
        },
        setExistingImage(url) {
            clearFile();
            renderImagePreview(url || '', previewId, placeholderId);
            removed = false;
        },
        isRemoved() {
            return removed;
        }
    };
}

export function renderImagePreview(value, previewId = 'fotoPreview', placeholderId = 'fotoPlaceholder') {
    const preview = document.getElementById(previewId);
    const placeholder = document.getElementById(placeholderId);
    if (!preview || !placeholder) {
        return;
    }

    if (value) {
        preview.src = value;
        preview.classList.remove('hidden');
        placeholder.classList.add('hidden');
        return;
    }

    preview.removeAttribute('src');
    preview.classList.add('hidden');
    placeholder.classList.remove('hidden');
}

function readAsDataUrl(file) {
    return new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(String(reader.result || ''));
        reader.onerror = () => reject(new Error('No se pudo leer la imagen seleccionada.'));
        reader.readAsDataURL(file);
    });
}
