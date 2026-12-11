const NeedsAttention = ({
    cleaningCounts,
    repairCounts,
    maintenanceSummary
}) => {

    const attentionItems = [
        {
            id: 'dirty',
            title: 'Awaiting Cleaning',
            number: cleaningCounts.DIRTY || 0
        },
        {
            id: 'inCleaning',
            title: 'Cleaning in Progress',
            number: cleaningCounts.IN_CLEANING || 0
        },
        {
            id: 'inRepair',
            title: 'Under Repair',
            number: repairCounts.IN_REPAIR || 0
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

                {attentionItems.map(item => (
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
                ))}

            </div>

        </section>
    );
};

export default NeedsAttention;