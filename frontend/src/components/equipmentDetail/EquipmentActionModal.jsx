import { useState } from 'react';

import Modal from '../common/Modal.jsx';
import Button from '../forms/inputs/Button.jsx';
import Input from '../forms/inputs/Input.jsx';
import Select from '../forms/inputs/Select.jsx';
import FormItem from '../forms/FormItem.jsx';

import { useData } from '@context/DataContext';
import * as equipmentService from '@services/equipmentService';

const EquipmentActionModal = ({
    equip,
    selectedAction,
    setSelectedAction,
    setEquip
}) => {

    const { rooms, people } = useData();

    const [notes, setNotes] = useState("");
    const [toRoomId, setToRoomId] = useState("");
    const [personId, setPersonId] = useState("");

    const [isSubmitting, setIsSubmitting] = useState(false);
    const [error, setError] = useState(null);

    // Action types

    const isMovement = selectedAction.id === "moveEquipment";

    const isAssignment =
        selectedAction.id === "assignEquipment" ||
        selectedAction.id === "reassignEquipment";

    // Select options

    const roomOptions = rooms
        .filter(room => room.id !== equip.currentRoomId)
        .map(room => ({
            value: room.id,
            label: `${room.departmentName} - ${room.name}`
        }));

    const personOptions = people
        .filter(person =>
            person.active &&
            person.id !== equip.assignedPersonId
        )
        .map(person => ({
            value: person.id,
            label: `${person.firstName} ${person.lastName}`
        }));

    // Event handlers

    const handleCancel = () => {
        setSelectedAction(null);
    };

    const handleConfirm = async () => {

        setError(null);

        // Validation

        if (isMovement && !toRoomId) {
            setError("Please select a destination room.");
            return;
        }

        if (isAssignment && !personId) {
            setError("Please select a person.");
            return;
        }

        if (notes.length > 500) {
            setError("Notes cannot exceed 500 characters.");
            return;
        }

        // Prepare request

        const request = {
            notes: notes
        };

        if (isMovement) {
            request.toRoomId = Number(toRoomId);
        }

        if (isAssignment) {
            request.personId = Number(personId);
        }

        // Submit request

        setIsSubmitting(true);

        try {

            let data;

            switch (selectedAction.id) {

                case "startUse":
                    data = await equipmentService.startUse(equip.id, request);
                    break;

                case "endUse":
                    data = await equipmentService.endUse(equip.id, request);
                    break;

                case "reportContamination":
                    data = await equipmentService.reportContamination(equip.id, request);
                    break;

                case "startCleaning":
                    data = await equipmentService.startCleaning(equip.id, request);
                    break;

                case "completeCleaning":
                    data = await equipmentService.completeCleaning(equip.id, request);
                    break;

                case "cancelCleaning":
                    data = await equipmentService.cancelCleaning(equip.id, request);
                    break;

                case "moveEquipment":
                    data = await equipmentService.moveEquipment(equip.id, request);
                    break;

                case "assignEquipment":
                    data = await equipmentService.assignEquipment(equip.id, request);
                    break;

                case "reassignEquipment":
                    data = await equipmentService.reassignEquipment(equip.id, request);
                    break;

                case "unassignEquipment":
                    data = await equipmentService.unassignEquipment(equip.id, request);
                    break;

                default:
                    throw new Error("Invalid equipment action.");
            }

            setEquip(data);
            setSelectedAction(null);

        } catch (error) {

            setError(
                error.response?.data?.message || error.message
            );

        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <Modal title={selectedAction.label}>

            <p>{equip.name}</p>
            <p>Asset Tag: {equip.assetTag}</p>

            {/* Movement */}

            {isMovement && (
                <FormItem>
                    <Select
                        id="toRoomId"
                        label="Destination Room"
                        value={toRoomId}
                        selectList={roomOptions}
                        handleSelected={e => setToRoomId(e.target.value)}
                        disabled={isSubmitting}
                        required
                    />
                </FormItem>
            )}

            {/* Assignment */}

            {isAssignment && (
                <FormItem>
                    <Select
                        id="personId"
                        label="Person"
                        value={personId}
                        selectList={personOptions}
                        handleSelected={e => setPersonId(e.target.value)}
                        disabled={isSubmitting}
                        required
                    />
                </FormItem>
            )}

            {/* Notes */}

            <FormItem>
                <Input
                    id="notes"
                    label="Notes"
                    value={notes}
                    handleChange={e => setNotes(e.target.value)}
                    disabled={isSubmitting}
                />
            </FormItem>

            {/* Error Message */}

            {error && (
                <p className="form-error">{error}</p>
            )}

            {/* Modal Buttons */}

            <div className="modal-buttons">

                <Button
                    id="action-cancel"
                    label="Cancel"
                    handleClick={handleCancel}
                    disabled={isSubmitting}
                />

                <Button
                    id="action-confirm"
                    label={isSubmitting ? "Processing..." : "Confirm"}
                    handleClick={handleConfirm}
                    disabled={isSubmitting}
                />

            </div>

        </Modal>
    );
};

export default EquipmentActionModal;