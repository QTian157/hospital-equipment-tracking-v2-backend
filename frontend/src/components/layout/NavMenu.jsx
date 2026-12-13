import { DynamicNavLink } from './DynamicNavLink';

export const NavMenu = () =>{

    const links = [
        { id: 1, to: '/', label: 'Overview' },
        { id: 2, to: '/equipmentList', label: 'Equipment' },
        { id: 3, to: '/about', label: 'About' }
    ];

    return (
        <nav>
            <ul className="nav-menu">
                {links.map(link => (
                    <li key={link.id}>
                        <DynamicNavLink to={link.to}>
                            {link.label}
                        </DynamicNavLink>
                    </li>
                ))}
            </ul>
        </nav>
    );
}