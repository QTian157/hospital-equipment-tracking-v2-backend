import ErrorPage from "../ErrorPage";
import LoadingPage from "../LoadingPage";
import EquipmentTable from './EquipmentTable.jsx';
import { useNavigate, useSearchParams} from 'react-router';

import { useEffect, useState} from 'react'
import Input from '../../forms/inputs/Input.jsx'
import Select from '../../forms/inputs/Select.jsx'

import { departments, statusList} from '../../../mockData/equipmentOptions.js'
import Button from "../../forms/inputs/Button.jsx";

import FormItem from "../../forms/FormItem.jsx"

import * as equipmentService from '@services/equipmentService';



const initialData = {
    department:"",
    status: "",
}

const initialQuery = {
    page: 0,
    size: 20,
    sortBy: "name",
    sortDir: "asc"
};

const departmentList = departments.map((d)=>d.name)

const EquipmentListPage = () =>{

    const navigate = useNavigate();
    const [searchParams, setSearchParams] = useSearchParams();

    // Equipment data
    const [equipmentPage, setEquipmentPage] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);
 
    // Search and filters
    const [keyWord, setKeyWord] = useState("");
    const [data, setData] = useState({ ...initialData });
    const [query, setQuery] = useState({ ...initialQuery });

    // Fetch equipment
    useEffect(() => {

        const fetchEquipment = async () => {
            setIsLoading(true);
            setError(null);

            try {
                const data = await equipmentService.searchEquipment(query);

                setEquipmentPage(data);

            } catch (error) {
                setError(
                    error.response?.data?.message ||
                    error.message
                );

            } finally {
                setIsLoading(false);
            }
        };

        fetchEquipment();

    }, [query]);

    // Navigation
    const handleGoToEquipmentAddPage = () => {
        navigate('/equipment/add');
    };


    // search filter for dashboard

    const handleDataChange = (domEvent) => {
        const { id, value } = domEvent.target;
        setData((prevData) => ({
            ...prevData,
            [id]: value,
        }));
    };
    
    const handleSearch = (domEvent) =>{
        setKeyWord(domEvent.target.value);
    }

    const handleSubmit = (domEvent)=>{
        domEvent.preventDefault();

        setQuery((prevQuery) => ({
            ...prevQuery,
            keyword: keyWord.trim() || undefined,
            page: 0
        }));
    }

    const handleClear = ()=>{
        setKeyWord("");
        setData({...initalData});
        setSearchParams({});
        setQuery({ ...initialQuery });
    }


    if (isLoading) {
        return (<LoadingPage dataName={'equipmentList'}/>)
    }else if (error) {
        return (
        <ErrorPage>
            {error}
        </ErrorPage>
        )
    }



    const equipmentList = equipmentPage?.data || [];





    return (
        <main >
            <div className="main-content">
                <h1>
                    Equipment Inventory
                </h1>
                <div className="equipment-layout">
                    <form className="equip-form" onSubmit={handleSubmit}>
                        <FormItem>
                            <Input 
                                id="search"
                                label="Search Equipment"
                                value={keyWord}
                                // ref={isAdded ? inputRef : null}
                                required={false}
                                handleChange={handleSearch}
                            />
                        </FormItem>
                        <FormItem>
                            <Select 
                                id="status"
                                label="status"
                                value={data.status}
                                required={false}
                                disabled={true}
                                handleSelected={handleDataChange}
                                selectList={statusList}
                            />
                        </FormItem>
                        <FormItem>
                            <Select 
                                id="department"
                                label="department"
                                value={data.department}
                                required={false}
                                disabled={true}
                                handleSelected={handleDataChange}
                                selectList={departmentList}
                            />
                        </FormItem>

                        <Button id="search" label='Search' type="submit" classes={'primary-button'} />
                        {/* Clear Filters / Reset Search */}
                        <Button id='clear-filters' label='Clear Filters' handleClick={handleClear} classes={'secondary-button'}/>
                    </form>
                    <div>
                        <Button id='add-equipment' label='Add Equipment' handleClick={handleGoToEquipmentAddPage} classes={'primary-button'}/>
                    </div>
                </div>
                <p>
                    {equipmentPage?.totalElements || 0} equipment found
                </p>

                {equipmentList.length === 0 ? (
                    <div>
                        <p>No equipment found. Try another keyword.</p>
                    </div>
                ) : (
                    <EquipmentTable equipmentList={equipmentList} />
                )}
            </div>
        </main>
    )
}

export default EquipmentListPage;