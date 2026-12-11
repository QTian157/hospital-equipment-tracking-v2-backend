const RecentActivity = ({ activities }) => {

    return (
        <section className="recent-activity">

            <h2>Recent Activity</h2>

            <div className="activity-list">

                {activities.map(activity => (

                    <div
                        key={`${activity.sourceType}-${activity.sourceId}`}
                        className="activity-item"
                    >

                        <strong className="activity-action">
                            {activity.action}
                        </strong>

                        <span className="activity-asset-tag">
                            {activity.equipmentAssetTag}
                        </span>

                        <span className="activity-description">
                            {activity.description}
                        </span>

                        <span className="activity-actor">
                            {activity.actorName}
                        </span>

                        <span className="activity-time">
                            {new Date(activity.occurredAt).toLocaleString()}
                        </span>

                    </div>

                ))}

            </div>

        </section>
    );
};

export default RecentActivity;