const StatusBadge = ({status})=>{
        if (!status) {
        return null;
    }

    const statusClass = status
        .toLowerCase()
        .replaceAll("_", "-")
        .replaceAll(" ", "-");

    const statusLabel = status.replaceAll("_", " ");
    return (
        <span className={`status-badge ${statusClass}`}>
            {statusLabel}
        </span>
    )
}

export default StatusBadge;