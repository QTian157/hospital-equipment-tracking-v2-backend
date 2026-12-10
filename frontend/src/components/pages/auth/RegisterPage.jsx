import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { useAuth } from '@context/AuthContext';
import './auth.css';

const RegisterPage = () => {

    const { register } = useAuth();
    const navigate = useNavigate();

    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [error, setError] = useState('');
    const [isLoading, setIsLoading] = useState(false);

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');

        if (password !== confirmPassword) {
            setError('Passwords do not match.');
            return;
        }

        setIsLoading(true);

        try {
            await register({ username, password });
            navigate('/login');
        } catch (error) {
            setError(
                error.response?.data?.message ||
                'Unable to register. Please try again.'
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

                    <h1>Create an account.</h1>
                    <p className="auth-subtitle">
                        Get started with hospital equipment tracking.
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
                                placeholder="Choose a username"
                                autoComplete="username"
                                maxLength={100}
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
                                placeholder="Create a password"
                                autoComplete="new-password"
                                minLength={8}
                                maxLength={72}
                                required
                            />

                            <small className="auth-hint">
                                Use 8 to 72 characters.
                            </small>
                        </div>

                        <div className="auth-field">
                            <label htmlFor="confirmPassword">
                                Confirm Password
                            </label>

                            <input
                                id="confirmPassword"
                                type="password"
                                value={confirmPassword}
                                onChange={(event) =>
                                    setConfirmPassword(event.target.value)
                                }
                                placeholder="Confirm your password"
                                autoComplete="new-password"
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
                            {isLoading
                                ? 'Creating account...'
                                : 'Create account'}
                        </button>

                    </form>

                    <p className="auth-footer">
                        Already have an account?{' '}
                        <Link to="/login">Sign in</Link>
                    </p>

                </div>
            </div>

        </div>
    );
};

export default RegisterPage;