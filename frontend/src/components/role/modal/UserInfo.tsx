import type {User} from "../../../redux/user/usersSlice.type"


const UserInfo = ({ user }: { user: User }) => (
    <div className="mb-4 min-w-0">
        <div className="truncate text-sm font-medium text-slate-800">{user.name}</div>
        <div className="truncate text-xs text-slate-500">{user.email}</div>
    </div>
)

export default UserInfo
