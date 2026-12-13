import { Link } from 'react-router';

const SummaryBar = ({ id, title, number, percentage, path }) => {

    return (
        <Link to={path} className="summary-column">

            <div className="summary-bar-track">

                <div
                    className={`summary-bar ${id}`}
                    style={{ height: `${percentage}%` }}
                >
                    <span className="summary-number">
                        {number}
                    </span>
                </div>

            </div>

            <span className="summary-label">
                {title}
            </span>

        </Link>
    );
};

export default SummaryBar;