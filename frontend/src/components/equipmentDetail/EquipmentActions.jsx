import Button from '../forms/inputs/Button.jsx';
import { useAuth } from '@context/AuthContext';

const EquipmentActions = ({ equip, type, onAction }) => {

    const { canEdit } = useAuth();

    // Equipment status
    const isIdle = equip.usageStatus === "IDLE";
    const isInUse = equip.usageStatus === "IN_USE";

    const isClean = equip.cleaningStatus === "CLEAN";
    const isDirty = equip.cleaningStatus === "DIRTY";
    const isInCleaning = equip.cleaningStatus === "IN_CLEANING";

    const isActive = equip.repairStatus === "ACTIVE";
    const isAvailable = equip.availability === "AVAILABLE";

    const isAssigned = equip.assignedPersonId != null;

    // Action conditions
    const canClean = isIdle && isActive && equip.requiresCleaning;
    const canMove = isIdle && equip.mobile;

    const actions = [
        {
            id: "startUse",
            label: "Start use",
            type: "usage",
            visible: isAvailable
        },
        {
            id: "endUse",
            label: "End use",
            type: "usage",
            visible: isInUse
        },
        {
            id: "reportContamination",
            label: "Report contamination",
            type: "cleaning",
            visible: canClean && isClean
        },
        {
            id: "startCleaning",
            label: "Start cleaning",
            type: "cleaning",
            visible: canClean && isDirty
        },
        {
            id: "completeCleaning",
            label: "Complete cleaning",
            type: "cleaning",
            visible: canClean && isInCleaning
        },
        {
            id: "cancelCleaning",
            label: "Cancel cleaning",
            type: "cleaning",
            visible: canClean && isInCleaning
        },
        {
            id: "moveEquipment",
            label: "Move equipment",
            type: "movement",
            visible: canMove
        },
        {
            id: "assignEquipment",
            label: "Assign",
            type: "assignment",
            visible: !isAssigned
        },
        {
            id: "reassignEquipment",
            label: "Reassign",
            type: "assignment",
            visible: isAssigned
        },
        {
            id: "unassignEquipment",
            label: "Unassign",
            type: "assignment",
            visible: isAssigned
        }
    ];

    if (!canEdit) {
        return null;
    }

    const visibleActions = actions.filter(action =>
        action.type === type && action.visible
    );

    if (visibleActions.length === 0) {
        return null;
    }

    return (
        <div className="equipment-actions">
            {visibleActions.map(action => (
                <Button
                    key={action.id}
                    id={action.id}
                    label={action.label}
                    classes="equipment-action-button"
                    handleClick={() => onAction(action)}
                />
            ))}
        </div>
    );
};

export default EquipmentActions;