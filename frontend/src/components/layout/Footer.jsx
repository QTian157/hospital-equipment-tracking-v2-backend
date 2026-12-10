export const Footer = () =>{
    let thisYear = new Date().getFullYear();
    return (
        <footer className="app-footer">
            <div>&copy; {thisYear} Hospital Equipment Tracking</div>
        </footer>
    )
}