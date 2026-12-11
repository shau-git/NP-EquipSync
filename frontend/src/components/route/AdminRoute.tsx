import { Navigate, Outlet } from "react-router-dom"
import { useAppSelector } from "../../redux/hooks"

export default function AdminRoute() {
    const { user } = useAppSelector((s) => s.auth)
    return user.roles?.includes("ROLE_ADMIN") ? <Outlet /> : <Navigate to="/" replace />
}