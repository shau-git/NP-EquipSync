import { useEffect } from 'react'
import { Outlet } from 'react-router-dom'
import { useAppSelector} from "../../redux/hooks"
import VITE_BACKEND_DOMAIN from "../../utils/backend_domain"
import LoadingScreen from "../shared/LoadingScreen"

const GOOGLE_LOGIN_URL = `${VITE_BACKEND_DOMAIN}/oauth2/authorization/google`  

function ProtectedRoute() {
    const { isInitialized, isAuthenticated, networkError } = useAppSelector((s) => s.auth)

    // Only redirect when we have a REAL answer, and the answer is "not logged in"
    useEffect(() => {
      if (isInitialized && !isAuthenticated && !networkError) {
        console.log("go to google")
        window.location.href = GOOGLE_LOGIN_URL
      } 
    }, [isInitialized, isAuthenticated, networkError])

    // 1. No reply yet: wait
    if (!isInitialized) return <LoadingScreen />

    // 2. Server unreachable: don't log out, just tell the user
    if (networkError && !isAuthenticated) {
      	return <div>Cannot reach the server. Please refresh to try again.</div>
    }

    // 3. Reply was 401: the effect above is redirecting to Google
    if (!isAuthenticated) return null

    // 4. Reply was 200: show the page
    return <Outlet />
}

export default ProtectedRoute