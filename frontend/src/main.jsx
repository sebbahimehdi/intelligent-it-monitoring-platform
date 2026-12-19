import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App.jsx'
import { PlatformProvider } from './context/PlatformContext.jsx'
import { ToastProvider } from './context/ToastContext.jsx'
import './styles.css'

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <BrowserRouter>
      <PlatformProvider>
        <ToastProvider>
          <App />
        </ToastProvider>
      </PlatformProvider>
    </BrowserRouter>
  </React.StrictMode>,
)
