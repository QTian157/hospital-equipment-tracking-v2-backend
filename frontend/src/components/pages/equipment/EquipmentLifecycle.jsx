import Card from '../../common/Card.jsx';

const EquipmentLifecycle = ({ equip }) => {

    const lifecycleItems = [
        {
            id: "usage",
            title: "Usage",
            status: equip.usageStatus
        },
        {
            id: "cleaning",
            title: "Cleaning",
            status: equip.cleaningStatus
        },
        {
            id: "repair",
            title: "Repair",
            status: equip.repairStatus
        }
    ];

    return (
        <section className="equipment-lifecycle">

            <h3>Lifecycle & operations.</h3>

            {lifecycleItems.map(item => (
                <Card
                    key={item.id}
                    classes={`lifecycle-card ${item.id}`}
                >
                    <span className="lifecycle-card-label">
                        {item.title}
                    </span>

                    <span className="lifecycle-card-status">
                        {item.status.toLowerCase().replaceAll("_", " ")}
                    </span>

                </Card>
            ))}

        </section>
    );
};

export default EquipmentLifecycle;