import { NavLink } from 'react-router';

export const DynamicNavLink = ({ to, children }) => {
    return (
        <NavLink
            to={to}
            className={({ isActive }) =>
                isActive ? 'link active-link' : 'link'
            }
        >
            {children}
        </NavLink>
    );
};