import { getPermissions } from './storage.js';

export function hasPermission(permissionName) {
    if (!permissionName) {
        return true;
    }
    return getPermissions().some((permission) => permission && permission.nombre === permissionName);
}

export function applyPermissionVisibility(root = document) {
    root.querySelectorAll('[data-permission]').forEach((element) => {
        const permissionName = element.dataset.permission;
        element.classList.toggle('is-hidden-by-permission', !hasPermission(permissionName));
    });
}

export function permissionNames() {
    return getPermissions().map((permission) => permission.nombre).filter(Boolean);
}
