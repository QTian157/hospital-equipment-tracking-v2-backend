import { Link } from 'react-router';

const NeedsAttention = ({
    cleaningCounts,
    repairCounts,
    maintenanceSummary
}) => {

    const attentionItems = [
        {
            id: 'dirty',
            title: 'Awaiting Cleaning',
            number: cleaningCounts.DIRTY || 0,
            path: '/equipmentList?cleaningStatus=DIRTY'
        },
        {
            id: 'inCleaning',
            title: 'Cleaning in Progress',
            number: cleaningCounts.IN_CLEANING || 0,
            path: '/equipmentList?cleaningStatus=IN_CLEANING'
        },
        {
            id: 'inRepair',
            title: 'Under Repair',
            number: repairCounts.IN_REPAIR || 0,
            path: '/equipmentList?repairStatus=IN_REPAIR'
        },
        {
            id: 'upcoming',
            title: 'Upcoming Maintenance (7 days)',
            number: maintenanceSummary.upcoming
        },
        {
            id: 'overdue',
            title: 'Overdue Maintenance',
            number: maintenanceSummary.overdue
        }
    ];

    return (
        <section className="needs-attention">

            <h2>Needs Attention</h2>

            <div className="attention-list">

                {attentionItems.map(item => {

                    if (item.path) {
                        return (
                            <Link
                                key={item.id}
                                to={item.path}
                                className={`attention-row ${item.id}`}
                            >
                                <span className="attention-label">
                                    {item.title}
                                </span>

                                <strong className="attention-number">
                                    {item.number}
                                </strong>
                            </Link>
                        );
                    }

                    return (
                        <div
                            key={item.id}
                            className={`attention-row ${item.id}`}
                        >
                            <span className="attention-label">
                                {item.title}
                            </span>

                            <strong className="attention-number">
                                {item.number}
                            </strong>
                        </div>
                    );
                })}

            </div>

        </section>
    );
};

export default NeedsAttention;