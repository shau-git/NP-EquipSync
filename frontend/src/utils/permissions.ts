import type { Role } from "../components/role/roles"

// generic: true if the user has at least one of the allowed roles
export const hasAnyRole = (userRoles: Role[] | undefined, allowed: Role[]): boolean =>
   !!userRoles?.some((r) => allowed.includes(r))

// policy: which roles can do which action (the only place you edit when rules change)
export const PERMISSIONS = {
    createTeam: ["ROLE_ENGINEER"],
    manageTeamMembers: ["ROLE_ENGINEER"],
    manageUserRoles: ["ROLE_ADMIN"],
    createMasterItems: ["ROLE_ENGINEER"],
    editMasterItems: ["ROLE_ADMIN"],
    manageOvens: ["ROLE_OVEN_MANAGER"]
} satisfies Record<string,  Role[]>

export type Action = keyof typeof PERMISSIONS

// can this user do this action?
export const checkPermission = (action: Action, userRoles: Role[] | undefined): boolean =>
    hasAnyRole(userRoles, PERMISSIONS[action])
