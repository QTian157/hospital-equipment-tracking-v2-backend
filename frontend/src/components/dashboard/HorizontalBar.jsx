const HorizontalBar = ({ title, items, total, displayValue }) => {

    const getPercentage = (number) => {
        return total === 0 ? 0 : number / total * 100;
    };

    return (
        <div className="horizontal-bar-row">

            <span className="horizontal-bar-label">
                {title}
            </span>

            <div className="horizontal-bar-track">

                {items.map(item => (
                    <div
                        key={item.id}
                        className={`horizontal-bar-segment ${item.id}`}
                        style={{
                            width: `${getPercentage(item.number)}%`
                        }}
                        title={`${item.title}: ${item.number}`}
                    />
                ))}

            </div>

            <span className="horizontal-bar-value">
                {displayValue}
            </span>

        </div>
    );
};

export default HorizontalBar;