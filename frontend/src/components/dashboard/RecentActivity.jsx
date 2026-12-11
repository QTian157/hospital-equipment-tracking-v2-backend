const RecentActivity = ({ activities }) => {

    return (
        <section className="recent-activity">

            <h2>Recent Activity</h2>

            <table className="activity-table">

                <thead>
                    <tr>
                        <th>Equipment</th>
                        <th>Action</th>
                        <th>Description</th>
                        <th>Performed By</th>
                        <th>Time</th>
                    </tr>
                </thead>

                <tbody>

                    {activities.map(activity => (
                        <tr key={`${activity.sourceType}-${activity.sourceId}`}>

                            <td>
                                <strong>
                                    {activity.equipmentName}
                                </strong>

                                <span className="activity-asset-tag">
                                    {activity.equipmentAssetTag}
                                </span>
                            </td>

                            <td>{activity.action}</td>

                            <td>{activity.description}</td>

                            <td>{activity.actorName}</td>

                            <td>
                                {new Date(activity.occurredAt).toLocaleString()}
                            </td>

                        </tr>
                    ))}

                </tbody>

            </table>

        </section>
    );
};

export default RecentActivity;