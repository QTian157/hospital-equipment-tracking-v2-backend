import Button from "../forms/inputs/Button";
import StatusBadge from "../statusBadge/StatusBadge";

const MaintenanceRecord = ({
    record,
    canEdit,
    canDelete,
    onAction
}) => {

    const isScheduled =
        record.maintenanceStatus === "SCHEDULED";

    const isInProgress =
        record.maintenanceStatus === "IN_PROGRESS";

    const buttonData = [
        {
            id: "edit",
            label: "Edit",
            visible: canEdit && isScheduled
        },
        {
            id: "start",
            label: "Start",
            visible: canEdit && isScheduled
        },
        {
            id: "complete",
            label: "Complete",
            visible: canEdit && isInProgress
        },
        {
            id: "cancel",
            label: "Cancel",
            visible: canEdit && isScheduled
        },
        {
            id: "delete",
            label: "Delete",
            visible: canDelete && isScheduled
        }
    ];

    return (
        <div className="maintenance-record">

            <div className="maintenance-record-header">

                <h4>
                    {record.maintenanceType.replaceAll("_", " ")}
                </h4>

                <StatusBadge status={record.maintenanceStatus} />

            </div>

            {record.scheduledAt && (
                <p>
                    Scheduled: {new Date(record.scheduledAt).toLocaleString()}
                </p>
            )}

            {record.startedAt && (
                <p>
                    Started: {new Date(record.startedAt).toLocaleString()}
                </p>
            )}

            {record.completedAt && (
                <p>
                    Completed: {new Date(record.completedAt).toLocaleString()}
                </p>
            )}

            {record.canceledAt && (
                <p>
                    Canceled: {new Date(record.canceledAt).toLocaleString()}
                </p>
            )}

            {record.requestedByPersonName && (
                <p>Requested by: {record.requestedByPersonName}</p>
            )}

            {record.performedBy && (
                <p>Performed by: {record.performedBy}</p>
            )}

            {record.overdue && (
                <p className="maintenance-overdue">Overdue</p>
            )}

            <div className="equipment-actions maintenance-record-actions">

                {buttonData
                    .filter(button => button.visible)
                    .map(button => (
                        <Button
                            key={button.id}
                            id={`maintenance-${record.id}-${button.id}`}
                            label={button.label}
                            classes="equipment-action-button"
                            handleClick={() => onAction(button.id, record)}
                        />
                    ))}

            </div>

        </div>
    );
};

export default MaintenanceRecord;