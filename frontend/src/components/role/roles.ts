export type Role = "ROLE_ADMIN" | "ROLE_OVEN_MANAGER" | "ROLE_ENGINEER" | "ROLE_OPERATOR"

export type TeamMember = { id: string; name: string; email: string; roles: Role[] }

// Operator is the locked default, so it's not in this list
export const EDITABLE_ROLES: Role[] = ["ROLE_ADMIN", "ROLE_OVEN_MANAGER", "ROLE_ENGINEER"]

export const sortRoles = (roles: Role[] = []): Role[] =>
  [...roles].sort((a, b) => ROLE_META[a].label.localeCompare(ROLE_META[b].label))

// edit the descriptions to match what each role can really do
export const ROLE_META: Record<Role, { label: string; description: string; badge: string }> = {
  ROLE_ADMIN: {
    label: "Admin",
    description: "Managing user roles",
    badge: "bg-purple-100 text-purple-700",
  },
  ROLE_OVEN_MANAGER: {
    label: "Oven Manager",
    description: "Manage ovens, schedules and reservations",
    badge: "bg-orange-100 text-orange-700",
  },
  ROLE_ENGINEER: {
    label: "Engineer",
    description: "Configure and maintain equipment",
    badge: "bg-blue-100 text-blue-700",
  },
  ROLE_OPERATOR: {
    label: "Operator",
    description: "Default for everyone",
    badge: "bg-slate-100 text-slate-600",
  },
}