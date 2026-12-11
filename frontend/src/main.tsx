import { StrictMode, useEffect } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.tsx'
import {Provider} from "react-redux"
import {ToastContainer} from "react-toastify"
import "react-toastify/dist/ReactToastify.css"
import { BrowserRouter, useLocation} from "react-router-dom"
import store from "./redux/store.ts"

// Scroll to top every time it mounts 
const ScrollToTop = () => {
  // to track the current URL path (e.g., changing from /home to /about).
  const { pathname } = useLocation();

  useEffect(() => {
    //This forces the browser window to instantly jump back to the top-left corner (x: 0, y: 0) so the user doesn't stay scrolled down at the bottom of the previous page.
    window.scrollTo({ top: 0, left: 0, behavior: 'instant' });
  }, [pathname]);

  // This is a "headless" component. It doesn't render any HTML elements on the screen; it only handles behavior behind the scenes.
  return null; // Renders nothing
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <Provider store={store}>
        <ToastContainer 
          style={{ zIndex: 2147483647  }}   // Higher than Cloudinary widget box
          className="custom-toast-container" 
        />
        <ScrollToTop />
        <App />
      </Provider>
    </BrowserRouter>
  </StrictMode>
)
