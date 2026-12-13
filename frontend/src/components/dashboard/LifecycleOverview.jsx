import HorizontalBar from './HorizontalBar';

const LifecycleOverview = ({
    usageCounts,
    cleaningCounts,
    repairCounts,
    total
}) => {

    const getPercentage = (number) => {
        return total === 0 ? 0 : number / total * 100;
    };

    const lifecycleItems = [
        {
            id: 'usage',
            title: 'Usage',
            percentage: getPercentage(
                usageCounts.IDLE || 0
            ),
            items: [
                {
                    id: 'idle',
                    title: 'Idle',
                    number: usageCounts.IDLE || 0
                },
                {
                    id: 'inUse',
                    title: 'In Use',
                    number: usageCounts.IN_USE || 0
                }
            ]
        },
        {
            id: 'cleaning',
            title: 'Cleaning',
            percentage: getPercentage(
                (cleaningCounts.CLEAN || 0) +
                (cleaningCounts.NOT_REQUIRED || 0)
            ),
            items: [
                {
                    id: 'clean',
                    title: 'Clean',
                    number: cleaningCounts.CLEAN || 0
                },
                {
                    id: 'notRequired',
                    title: 'Not Required',
                    number: cleaningCounts.NOT_REQUIRED || 0
                },
                {
                    id: 'dirty',
                    title: 'Dirty',
                    number: cleaningCounts.DIRTY || 0
                },
                {
                    id: 'inCleaning',
                    title: 'In Cleaning',
                    number: cleaningCounts.IN_CLEANING || 0
                }
            ]
        },
        {
            id: 'repair',
            title: 'Repair',
            percentage: getPercentage(
                repairCounts.ACTIVE || 0
            ),
            items: [
                {
                    id: 'active',
                    title: 'Active',
                    number: repairCounts.ACTIVE || 0
                },
                {
                    id: 'inRepair',
                    title: 'In Repair',
                    number: repairCounts.IN_REPAIR || 0
                }
            ]
        }
    ];

    return (
        <section className="lifecycle-overview">

            <h2>Lifecycle Overview</h2>

            {lifecycleItems.map(item => (
                <HorizontalBar
                    key={item.id}
                    title={item.title}
                    items={item.items}
                    total={total}
                    displayValue={`${item.percentage.toFixed(1)}%`}
                />
            ))}

        </section>
    );
};

export default LifecycleOverview;