
import { useNavigate } from 'react-router';
import { useAuth } from '@context/AuthContext';
import { NavMenu } from './NavMenu';

export const Header = () => {

    const { auth, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <header className="app-header">

            <div className="brand">
                <span className="brand-name">MedAsset</span>
                <span className="brand-subtitle">
                    Equipment Tracking
                </span>
            </div>

            <NavMenu />

            <div className="header-user">

                <div className="user-avatar">
                    {auth.username.charAt(0).toUpperCase()}
                </div>

                <div className="user-info">
                    <span>{auth.username}</span>
                    <span className="user-role">
                        {auth.userRole}
                    </span>
                </div>

                <button onClick={handleLogout}>
                    Log Out
                </button>

            </div>

        </header>
    );
};
