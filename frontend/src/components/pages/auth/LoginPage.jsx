import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { useAuth } from '@context/AuthContext';
import './auth.css';

const LoginPage = () => {

    const { login } = useAuth();
    const navigate = useNavigate();

    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [isLoading, setIsLoading] = useState(false);

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');
        setIsLoading(true);

        try {
            await login({ username, password });
            navigate('/');
        } catch (error) {
            setError(
                error.response?.data?.message || 'Unable to log in. Please try again.'
            );
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="auth-page">

            <div className="auth-visual">
                <div className="auth-brand">MedAsset</div>

                <div className="auth-intro">
                    <h1>Hospital Equipment Tracking</h1>
                    <p>
                        Track equipment, manage maintenance,
                        and support efficient hospital operations.
                    </p>
                </div>
            </div>

            <div className="auth-content">
                <div className="auth-form-container">

                    <h1>Welcome back.</h1>
                    <p className="auth-subtitle">
                        Sign in to your account to continue.
                    </p>

                    <form
                        className="auth-form"
                        onSubmit={handleSubmit}
                    >

                        <div className="auth-field">
                            <label htmlFor="username">
                                Username
                            </label>

                            <input
                                id="username"
                                type="text"
                                value={username}
                                onChange={(event) =>
                                    setUsername(event.target.value)
                                }
                                placeholder="Enter your username"
                                autoComplete="username"
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label htmlFor="password">
                                Password
                            </label>

                            <input
                                id="password"
                                type="password"
                                value={password}
                                onChange={(event) =>
                                    setPassword(event.target.value)
                                }
                                placeholder="Enter your password"
                                autoComplete="current-password"
                                required
                            />
                        </div>

                        {error && (
                            <p className="auth-error" role="alert">
                                {error}
                            </p>
                        )}

                        <button
                            className="auth-submit-button"
                            type="submit"
                            disabled={isLoading}
                        >
                            {isLoading ? 'Signing in...' : 'Sign in'}
                        </button>

                    </form>

                    <p className="auth-footer">
                        Don't have an account?{' '}
                        <Link to="/register">Create an account</Link>
                    </p>

                </div>
            </div>

        </div>
    );
};

export default LoginPage;