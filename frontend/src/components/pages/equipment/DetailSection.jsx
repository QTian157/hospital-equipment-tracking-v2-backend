const DetailSection = ({ title, items, children, classes = "" }) => {

    return (
        <section className={`detail-section ${classes}`}>

            {title && <h3>{title}</h3>}

            {items.map(({ label, value }) => (
                <div className="detail-field" key={label}>
                    <span className="detail-label">{label}</span>
                    <span className="detail-value">{value}</span>
                </div>
            ))}

            {children}

        </section>
    );
};

export default DetailSection;