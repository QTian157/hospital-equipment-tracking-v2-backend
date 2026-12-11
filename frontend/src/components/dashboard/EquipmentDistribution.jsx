import HorizontalBar from './HorizontalBar';

const EquipmentDistribution = ({title, counts, total, showBar = false}) => {

    const labels = Object.keys(counts).sort((a, b) => counts[b] - counts[a]);

    const getPercentage = (number) => {
        return total === 0 ? 0 : number / total * 100;
    };

    return (
        <section className="equipment-distribution">

            <h2>{title}</h2>

            <div className="distribution-list">

                {labels.map(label => (

                    showBar ? (

                        <HorizontalBar
                            key={label}
                            title={label}
                            items={[
                                {
                                    id: 'department',
                                    title: label,
                                    number: counts[label]
                                }
                            ]}
                            total={total}
                            displayValue={counts[label]}
                        />

                    ) : (

                        <div key={label} className="distribution-row">

                            <span className="distribution-label">
                                {label}
                            </span>

                            <strong className="distribution-number">
                                {counts[label]}
                            </strong>

                            <span className="distribution-percentage">
                                {getPercentage(counts[label]).toFixed(1)}%
                            </span>

                        </div>

                    )

                ))}

            </div>

        </section>
    );
};

export default EquipmentDistribution;