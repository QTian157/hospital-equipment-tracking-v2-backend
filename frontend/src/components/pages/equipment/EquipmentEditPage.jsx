import { useParams, useNavigate } from "react-router"
import ErrorPage from '../../common/ErrorPage'
import GoBack from '../../common/GoBack'
import LoadingPage from '../../common/LoadingPage'

import EquipmentForm from '@components/equipmentForm/EquipmentForm.jsx';

import { useEffect, useState } from 'react';
import { useAuth } from '@context/AuthContext';
import * as equipmentService from '@services/equipmentService';



const EquipmentEditPage = ()=>{

    const {id} = useParams();
    const navigate = useNavigate();

    const { canEdit } = useAuth();

    const [equip, setEquip] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    const handleGoToEquipmentListPage = () => {
        navigate('/equipmentList');
    };

    useEffect(() => {

        const fetchEquipment = async () => {
            setIsLoading(true);
            setError(null);

            try {
                const result = await equipmentService.getEquipmentById(id);
                setEquip(result);

            } catch (error) {
                setError(error.response?.data?.message || error.message);

            } finally {
                setIsLoading(false);
            }
        };

        fetchEquipment();

    }, [id]);

    if (!canEdit) {
        return (
            <ErrorPage>
                You do not have permission to edit equipment.
            </ErrorPage>
        )
    }

    if (isLoading) {
        return (<LoadingPage dataName={'equipmentEdit'}/>)
    } 
    if (error) {
        return (
            <ErrorPage>
                {error}
            </ErrorPage>
        )
    }
    return (
        <main className="main-content">
            <EquipmentForm
                key={equip.id}
                equip={equip}
                mode="edit"
            />
        </main>
    )
}

export default EquipmentEditPage;
