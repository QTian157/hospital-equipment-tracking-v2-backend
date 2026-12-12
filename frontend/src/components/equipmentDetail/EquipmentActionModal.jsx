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

            const data = await equipmentService[selectedAction.id](
                equip.id,
                request
            );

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