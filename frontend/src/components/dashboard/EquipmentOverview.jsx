import SummaryBar from './SummaryBar';

import './dashboard.css';

const EquipmentOverview = ({
    equipmentSummary,
    readinessPercentage
}) => {

    const summaryItems = [
        {
            id: 'total',
            title: 'Total',
            number: equipmentSummary.total,
            path: '/equipmentList'
        },
        {
            id: 'available',
            title: 'Available',
            number: equipmentSummary.available,
            path: '/equipmentList?availability=AVAILABLE'
        },
        {
            id: 'inUse',
            title: 'In Use',
            number: equipmentSummary.inUse,
            path: '/equipmentList?availability=IN_USE'
        },
        {
            id: 'unavailable',
            title: 'Unavailable',
            number: equipmentSummary.unavailable,
            path: '/equipmentList?availability=UNAVAILABLE'
        }
    ];
    const getPercentage = (number) => {
        return equipmentSummary.total === 0
            ? 0
            : number / equipmentSummary.total * 100;
    };

    return (
        <section className="equipment-overview">

            <div className="overview-intro">

                <p className="dashboard-eyebrow">
                    Dashboard
                </p>

                <h1>
                    Equipment Operations<span>.</span>
                </h1>

                <p className="dashboard-subtitle">
                    Real-time readiness, lifecycle status,
                    and operational priorities.
                </p>

                <div className="operational-readiness">

                    <h2>Operational Readiness</h2>

                    <div className="readiness-percentage">
                        {readinessPercentage.toFixed(1)}%
                    </div>

                    <p>
                        {equipmentSummary.available} of {equipmentSummary.total} assets ready for use
                    </p>

                </div>

            </div>

            <div className="overview-chart">

                <div className="summary-chart">
                    {summaryItems.map(item => (
                        <SummaryBar
                            key={item.id}
                            id={item.id}
                            title={item.title}
                            number={item.number}
                            percentage={getPercentage(item.number)}
                            path={item.path}
                        />
                    ))}
                </div>

                <div className="summary-legend">
                    {summaryItems
                        .filter(item => item.id !== 'total')
                        .map(item => (
                            <div
                                key={item.id}
                                className="legend-item"
                            >
                                <span
                                    className={`legend-dot ${item.id}`}
                                />

                                <span>{item.title}</span>

                                <strong>{item.number}</strong>

                                <span>
                                    {getPercentage(item.number).toFixed(1)}%
                                </span>
                            </div>
                        ))}
                </div>

            </div>

        </section>
    );
};

export default EquipmentOverview;