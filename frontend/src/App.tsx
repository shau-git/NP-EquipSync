import {useEffect} from 'react'
import { Routes, Route } from 'react-router-dom'
import {useAppDispatch} from "./redux/hooks.ts"
import {fetchCurrentUser} from "./redux/auth/authSlice.ts"
import ProtectedRoute from "./components/route/ProtectedRoute.tsx"
import MainLayout from './layouts/MainLayout.tsx'
import {InventoryPage, MasterItemPage, UserRoleManagementPage, TeamPage} from "./config/PageConfig.ts"
import AdminRoute from './components/route/AdminRoute.tsx'

const App = () => {

  const dispatch = useAppDispatch()

  useEffect(() => {
    dispatch(fetchCurrentUser()) // the /api/user/currentUser call
  }, [dispatch])

  return (
    <Routes>
      {/* Layout route 1: access guard.
          Checks the login status (from Redux, filled by /auth/me). If the user is not logged in,
          it redirects to the Google login. Every Route nested inside is protected. */}
      <Route element={<ProtectedRoute />}>

        {/* Layout route 2: page frame.
            Draws the Sidebar once and renders the matched page in its <Outlet />,
            so the Sidebar stays mounted when navigating between pages. */}
        <Route element={<MainLayout />}>
          {/* Protected pages (shown beside the Sidebar) */}
          <Route path="/" element={<InventoryPage />} />
          <Route path="/team" element={<TeamPage />}/>
          <Route path="/master-item" element={<MasterItemPage />}/>
          {/* <Route path="/team" element={<UserManagementPage />}/> */}

          {/* admin only */}
          <Route element={<AdminRoute />}>
            <Route path="/admin/role-management" element={<UserRoleManagementPage />} />
          </Route>

          {/* 404 Catch-all Route */}
          <Route path="*" element={<InventoryPage/>} />
        </Route>
      </Route>     

    </Routes>
  )
}

export default App