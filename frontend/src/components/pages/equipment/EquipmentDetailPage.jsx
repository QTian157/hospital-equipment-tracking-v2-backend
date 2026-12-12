import { useNavigate, useParams } from 'react-router';
import ErrorPage from '../ErrorPage';
import GoBack from '../../common/GoBack';
import LoadingPage from '../LoadingPage';
import { useEffect, useState } from "react";
import EquipDeleteConfirmation from './EquipDeleteConfirmation.jsx'

import Button from '../../forms/inputs/Button.jsx'
import equipmentImages from "../../../mockData/equipmentImages.js";

import * as equipmentService from '@services/equipmentService';
import { useAuth } from '@context/AuthContext';
import StatusBadge from '../../statusBadge/StatusBadge.jsx';
import DetailSection from '../../equipmentDetail/DetailSection.jsx';

import EquipmentActions from '../../equipmentDetail/EquipmentActions.jsx';
import EquipmentActionModal from '../../equipmentDetail/EquipmentActionModal.jsx';


const EquipmentDetailPage = ()=>{

    const {id} = useParams();

    const navigate = useNavigate();

    const { canEdit, canDelete } = useAuth();

    const [equip, setEquip] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    const [selectedAction, setSelectedAction] = useState(null);


    const handleGoToEquipmentListPage = () => {
        navigate('/equipmentList');
    };

    const handleGoToEquipmentEditPage = ()=>{
        navigate(`/equipment/details/${id}/edit`)
    }
    const handleShowDeleteModal = ()=> {
        setShowDeleteModal(true)
    }

    const [showDeleteModal, setShowDeleteModal] = useState(false);
    
    useEffect(() => {

        const fetchEquipment = async () => {

            setIsLoading(true);
            setError(null);

            try {
                const data = await equipmentService.getEquipmentById(id);
                setEquip(data);

            } catch (error) {
                setError(
                    error.response?.data?.message || error.message
                );

            } finally {
                setIsLoading(false);
            }
        };

        fetchEquipment();

    }, [id]);
    
    if (isLoading){
        return (<LoadingPage dataName={'equipmentDetail'}/>)
    }
    
    if (error || !equip) {
        return (
            <ErrorPage>
                <p>{error || "Sorry, that equipment does not exist!"}</p>
                <GoBack
                    text={'Back to Equipment List'}
                    handleClick={handleGoToEquipmentListPage}
                />
            </ErrorPage>
        );
    }

    const equipmentInfo = [
        { label: "Asset Tag", value: equip.assetTag },
        { label: "Serial Number", value: equip.serialNumber },
        { label: "Type", value: equip.type },
        { label: "Category", value: equip.category },
        { label: "Owning Department", value: equip.departmentName },
        { label: "Requires Cleaning", value: equip.requiresCleaning ? "Yes" : "No" }
    ];

    const locationInfo = [
        { label: "Current Room", value: equip.currentRoomName || "—" },
        { label: "Current Department", value: equip.currentRoomDepartmentName || "—" }
    ];

    const assignmentInfo = [
        { label: "Assigned To", value: equip.assignedPersonName || "Unassigned" },
        { label: "Assigned At", value: equip.assignedAt || "—" }
    ];

    const maintenanceInfo = [
        { label: "Last Maintenance", value: equip.lastMaintenanceAt || "—" },
        { label: "Next Scheduled", value: equip.nextScheduledAt || "—" }
    ];

    return (
        <main>
            <div className="main-content equipment-detail">

                {/* Navigation and CRUD Actions */}

                <div className="detail-toolbar">

                    <GoBack
                        text="Back to Equipment List"
                        handleClick={handleGoToEquipmentListPage}
                    />

                    <div className="detail-buttons">

                        {canEdit && (
                            <Button
                                id="edit-equip"
                                label="Edit Equipment"
                                handleClick={handleGoToEquipmentEditPage}
                            />
                        )}

                        {canDelete && (
                            <Button
                                id="delete-equip"
                                label="Delete Equipment"
                                handleClick={handleShowDeleteModal}
                            />
                        )}

                    </div>
                </div>

                {/* Equipment Header */}

                <div className="equipment-detail-header">

                    <p className="dashboard-eyebrow">
                        EQUIPMENT / {equip.assetTag}
                    </p>

                    <h1>{equip.name}<span>.</span></h1>

                    <div className="equipment-header-status">

                        <StatusBadge status={equip.availability} />

                        <span className="equipment-mobility">
                            {equip.mobile ? "Mobile Equipment" : "Fixed Equipment"}
                        </span>

                    </div>

                </div>

                {/* Upper Section */}

                <div className="equipment-detail-upper">

                    {/* Left Column */}

                    <div className="equipment-detail-primary">

                        <div className="equipment-profile">

                            <img
                                className="equipment-image"
                                src={equipmentImages[equip.type] || "/images/default-equipment.png"}
                                alt={equip.name}
                            />

                            <DetailSection
                                items={equipmentInfo}
                                classes="equipment-basic-info"
                            />

                        </div>

                        <section className="detail-section equipment-lifecycle">

                            <h3>Lifecycle & operations.</h3>

                            <div className="detail-field">
                                <span className="detail-label">Usage</span>

                                <StatusBadge status={equip.usageStatus} />

                                <EquipmentActions
                                    equip={equip}
                                    type="usage"
                                    onAction={setSelectedAction}
                                />
                            </div>

                            <div className="detail-field">
                                <span className="detail-label">Cleaning</span>

                                <StatusBadge status={equip.cleaningStatus} />

                                <EquipmentActions
                                    equip={equip}
                                    type="cleaning"
                                    onAction={setSelectedAction}
                                />
                            </div>

                            <div className="detail-field">
                                <span className="detail-label">Repair</span>

                                <StatusBadge status={equip.repairStatus} />
                            </div>

                        </section>

                    </div>

                    {/* Right Column */}

                    <div className="equipment-detail-sidebar">

                        <DetailSection
                            title="Current location."
                            items={locationInfo}
                            classes="equipment-location"
                        >
                            <EquipmentActions
                                equip={equip}
                                type="movement"
                                onAction={setSelectedAction}
                            />
                        </DetailSection>

                        <DetailSection
                            title="Responsibility."
                            items={assignmentInfo}
                            classes="equipment-assignment"
                        >
                            <EquipmentActions
                                equip={equip}
                                type="assignment"
                                onAction={setSelectedAction}
                            />
                        </DetailSection>

                    </div>

                </div>

                {/* Lower Section */}

                <div className="equipment-detail-lower">

                    <section className="equipment-maintenance">

                        <DetailSection
                            title="Maintenance."
                            items={maintenanceInfo}
                            classes="maintenance-summary"
                        />

                        <div className="maintenance-history">
                            {/* Maintenance Records in the future */}
                        </div>

                    </section>

                    <section className="equipment-history">
                        <h3>Equipment history.</h3>
                    </section>

                </div>

                {/* Delete Confirmation */}

                {showDeleteModal && canDelete && (
                    <EquipDeleteConfirmation
                        equip={equip}
                        setShowDeleteModal={setShowDeleteModal}
                    />
                )}
                {/* Equipment Action Modal */}

                {selectedAction && canEdit && (
                    <EquipmentActionModal
                        equip={equip}
                        selectedAction={selectedAction}
                        setSelectedAction={setSelectedAction}
                        setEquip={setEquip}
                    />
                )}

            </div>
        </main>
    );
};



export default EquipmentDetailPage;