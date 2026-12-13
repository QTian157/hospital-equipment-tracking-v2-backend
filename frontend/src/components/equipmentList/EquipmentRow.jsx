import { Link } from "react-router";
import StatusBadge from "../statusBadge/StatusBadge.jsx"
import equipmentImages from "../../mockData/equipmentImages.js";

const EquipmentRow = ({equip})=>{

    const lifecycleStatuses = [
        equip.usageStatus,
        equip.cleaningStatus,
        equip.repairStatus
    ];

    return (
        <tr>
            <td>
                <div className="equipment-table-item">
                    <img
                        className="equipment-thumbnail"
                        src={equipmentImages[equip.type] || "/images/default-equipment.png"}
                        alt={equip.name}
                    />

                    <div>
                        <div>{equip.name}</div>
                        <div>{equip.assetTag}</div>
                    </div>
                </div>
            </td>
            <td>{equip.departmentName}</td>
            <td>
                <div>{equip.currentRoomName || "—"}</div>
                <div>{equip.currentRoomDepartmentName}</div>
            </td>

            <td>
                {equip.mobile ? "Mobile" : "Fixed"}
            </td>

            <td>
                <div className="lifecycle-statuses">
                    {lifecycleStatuses.map((status) => (
                        <StatusBadge
                            key={status}
                            status={status}
                        />
                    ))}
                </div>
            </td>


            <td>
                <StatusBadge status={equip.availability} />
            </td>

            <td>
                {equip.assignedPersonName || "Unassigned"}
            </td>


            <td>
                <Link
                    className="text-link"
                    to={`/equipment/details/${equip.id}`}
                >
                    View Details
                </Link>
            </td>
        </tr>
    );
}

export default EquipmentRow;