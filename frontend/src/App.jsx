

import {Footer} from './components/layout/Footer'
import {Header} from './components/layout/Header'

import {Routes, Route, Navigate} from 'react-router'
import AboutPage from './components/pages/AboutPage'
import DashboardPage from './components/pages/DashboardPage'
import EquipmentListPage from './components/pages/equipment/EquipmentListPage'
import EquipmentDetailPage from './components/pages/equipment/EquipmentDetailPage'

import EquipmentEditPage from './components/pages/equipment/EquipmentEditPage'
import EquipmentAddPage from './components/pages/equipment/EquipmentAddPage'



import { useAuth } from '@context/AuthContext';
import LoginPage from '@components/pages/auth/LoginPage';
import RegisterPage from '@components/pages/auth/RegisterPage';




function App() {


  const { isAuthenticated } = useAuth();
  


  return (
    !isAuthenticated ? (
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    ) : (
      <div id="body-container">
        <Header />

        <div className="page-container">


          <Routes>
            <Route 
              path="/" 
              element={ 
                <DashboardPage />}
            />
            <Route 
              path="/equipmentList" 
              element={
                <EquipmentListPage />
              }
            />
            <Route path="/about" element={ <AboutPage />}/>
            <Route 
              path="/equipment/details/:id" 
              element={
                <EquipmentDetailPage />
              } 
            />
            <Route 
              path="/equipment/details/:id/edit" 
              element={<EquipmentEditPage />} 
            
            />

            <Route 
              path="/equipment/add" 
              element={<EquipmentAddPage />} 
            
            />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </div>

        <Footer />
      </div>
    )
  );
}

export default App
