const HistoryActivity = ({ item }) => {

    return (
        <div className={`history-item ${item.type}`}>

            <div className="history-item-header">

                <h4>{item.title}</h4>

                <span className="history-date">
                    {new Date(item.changedAt).toLocaleString()}
                </span>

            </div>

            <p className="history-description">
                {item.description}
            </p>

            <p className="history-user">
                By {item.changedBy}
            </p>

            {item.notes && (
                <p className="history-notes">
                    {item.notes}
                </p>
            )}

        </div>
    );
};

export default HistoryActivity;