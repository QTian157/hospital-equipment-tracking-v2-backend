const SummaryBar = ({ id, title, number, percentage }) => {

    return (
        <div className="summary-column">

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

        </div>
    );
};

export default SummaryBar;