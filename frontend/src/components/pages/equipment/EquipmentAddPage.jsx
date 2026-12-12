
import ErrorPage from '../ErrorPage'

import LoadingPage from '../LoadingPage'

import EquipmentForm from './EquipmentForm.jsx'

import { useAuth } from '@context/AuthContext';
import { useData } from '@context/DataContext';


const EquipmentAddPage = () =>{

    const { canEdit } = useAuth();
    const { isLoading, error } = useData();

    if (!canEdit) {
        return (
            <ErrorPage>
                You do not have permission to add equipment.
            </ErrorPage>
        )
    }
    if (isLoading) {
        return (<LoadingPage dataName="add equipment"/>)
    } 
    if(error) {
        return (
            <ErrorPage>
                {error}
            </ErrorPage>
        )
    } 
    return (
        <main className="main-content" >
            <EquipmentForm mode="add" />
        </main>
    )

}

export default EquipmentAddPage;