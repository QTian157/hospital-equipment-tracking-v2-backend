import { useNavigate } from 'react-router';
import { useAuth } from '@context/AuthContext';

export const Header = () => {
    const { auth, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <header>
            <div className="tracker">
                <strong>Hospital Equipment Tracking</strong>
            </div>

            <div className="header-user">
                <span>{auth.username}</span>
                <span>{auth.userRole}</span>

                <button onClick={handleLogout}>
                    Log Out
                </button>
            </div>
        </header>
    );
};