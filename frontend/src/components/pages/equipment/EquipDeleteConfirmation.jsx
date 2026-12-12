import { useNavigate} from 'react-router';

import Button from '../../forms/inputs/Button.jsx'

import equipmentImages from "../../../mockData/equipmentImages.js";
import { useState } from 'react';
import * as equipmentService from '@services/equipmentService';

const EquipDeleteConfirmation = ({equip, setShowDeleteModal}) =>{
    const navigate = useNavigate();

    const [isDeleting, setIsDeleting] = useState(false);
    const [error, setError] = useState(null);

    const handleClose = ()=>{
        setShowDeleteModal(false);
    }

    const handleDeleteToEquipmentListPage = async () => {

        setIsDeleting(true);
        setError(null);

        try {
            await equipmentService.deleteEquipment(equip.id);

            setShowDeleteModal(false);
            navigate("/equipmentList");

        } catch (error) {
            setError(error.response?.data?.message || error.message);

        } finally {
            setIsDeleting(false);
        }
    };



    return (
        <div className="modal-overlay">
            <div className="modal-content">
                <h2>Delete Equipment?</h2>
                <div className="delete-layout">
                    <div className="delete-equip-info">
                        <p> <strong>NAME:</strong> {equip.name}</p>
                        <p> <strong>ASSET TAG:</strong> {equip.assetTag}</p>
                        <p> <strong>STATUS:</strong> {equip.availability}</p>
                        <h3>EQUIPMENT DETAIL INFORMATION</h3>
                        <p> <strong>TYPE:</strong> {equip.type}</p>
                        <p> <strong>CATEGORY:</strong> {equip.category}</p>
                        <p> <strong>SERIAL NUMBER:</strong> {equip.serialNumber}</p>
                        <p><strong>MOBILE:</strong> {equip.mobile ? "Mobile Equipment" : "Fixed Equipment"}</p>
                        <h3>LOCATION</h3>
                        <p> <strong>DEPARTMENT:</strong> {equip.departmentName}</p>
                        <p> <strong>ROOM:</strong> {equip.currentRoomName || "Not assigned"}</p>
                    </div>
                    <div className="equipment-image-delete">
                        <img
                            className="equipment-image"
                            src={equipmentImages[equip.type] || "/images/default-equipment.png"}
                            alt={equip.name}
                        />
                    </div>
                </div>

                <p className="delete-warning">
                    Are you sure you want to delete this equipment?
                    This action cannot be undone.

                </p>
                {error && (
                    <p className="form-error">{error}</p>
                )}
                <div className="modal-buttons">
                    <Button id="confirm-cancel" label={'Cancel'} handleClick={handleClose} disabled={isDeleting}/>
                    <Button id="confirm-delete" label={'Delete'} handleClick={handleDeleteToEquipmentListPage} disabled={isDeleting}/>
                </div>

            </div>

        </div>
    )

}

export default EquipDeleteConfirmation;