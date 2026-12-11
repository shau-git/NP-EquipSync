type ConfirmMessageProp = {
    username: string;
}

const ConfirmMessage = ({username}:ConfirmMessageProp) => {
    return (
        <div className="mt-4 rounded-xl bg-amber-50 p-3 text-sm text-amber-800 ring-1 ring-amber-200">
            Grant <b>Admin</b> access to {username}? Admins can manage all users and roles.
        </div>
    )
}

export default ConfirmMessage