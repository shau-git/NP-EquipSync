import { ROLE_META, type Role } from "./roles"

const RoleBadges = ({ roles }: { roles: Role[] }) => {
  const extra = roles.filter((r) => r !== "ROLE_OPERATOR")
  const shown: Role[] = extra.length ? extra : ["ROLE_OPERATOR"]

  return (
    <div className="flex flex-wrap justify-end gap-1 md:justify-start">
      {shown.map((r) => (
        <span key={r} className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${ROLE_META[r].badge}`}>
          {ROLE_META[r].label}
        </span>
      ))}
    </div>
  )
}

export default RoleBadges