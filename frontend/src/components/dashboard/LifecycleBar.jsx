const LifecycleBar = ({ title, items, total, percentage }) => {

    const getPercentage = (number) => {
        return total === 0 ? 0 : number / total * 100;
    };

    return (
        <div className="lifecycle-row">

            <span className="lifecycle-label">
                {title}
            </span>

            <div className="lifecycle-track">

                {items.map(item => (
                    <div
                        key={item.id}
                        className={`lifecycle-segment ${item.id}`}
                        style={{
                            width: `${getPercentage(item.number)}%`
                        }}
                        title={`${item.title}: ${item.number}`}
                    />
                ))}

            </div>

            <span className="lifecycle-percentage">
                {percentage.toFixed(1)}%
            </span>

        </div>
    );
};

export default LifecycleBar;