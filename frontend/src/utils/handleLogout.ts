import {logoutUser} from "../redux/auth/authSlice"
import store from "../redux/store"
import { toast } from "react-toastify"



const handleLogout = async () => {
    try {
        await store.dispatch(logoutUser()).unwrap()  // backend deletes the cookie, Redux clears the user
        // isAuthenticated is now false, so the guard redirects to Google by itself
    } catch {
        toast.error("Couldn't log out. Check your connection and try again.")
    }
}

export default handleLogout