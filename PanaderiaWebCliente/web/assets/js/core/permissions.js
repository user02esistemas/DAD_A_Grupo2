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
    root.querySelectorAll('[data-permissions]').forEach((element) => {
        const permissionNames = element.dataset.permissions.split(',').map((permission) => permission.trim()).filter(Boolean);
        element.classList.toggle('is-hidden-by-permission', !permissionNames.some((permission) => hasPermission(permission)));
    });
}

export function permissionNames() {
    return getPermissions().map((permission) => permission.nombre).filter(Boolean);
}
