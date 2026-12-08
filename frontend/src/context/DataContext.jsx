import {createContext, useContext, useEffect, useState} from 'react';

import { useAuth } from './AuthContext';
import * as referenceDataService from '@services/referenceDataService';

const DataContext = createContext(null);

export const DataProvider = ({ children }) => {

    const { auth, isAuthenticated } = useAuth();

    const [departments, setDepartments] = useState([]);
    const [rooms, setRooms] = useState([]);
    const [people, setPeople] = useState([]);

    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState(null);

    useEffect(() => {

        let cancelled = false;

        // Reset reference data
        setDepartments([]);
        setRooms([]);
        setPeople([]);
        setError(null);

        if (!isAuthenticated) {
            setIsLoading(false);
            return;
        }

        // Load reference data
        const fetchReferenceData = async () => {
            setIsLoading(true);

            try {
                const [departments, rooms, people] =
                    await Promise.all([
                        referenceDataService.getDepartments(),
                        referenceDataService.getRooms(),
                        referenceDataService.getPeople(),
                    ]);

                if (cancelled) return;

                setDepartments(departments);
                setRooms(rooms);
                setPeople(people);

            } catch (error) {
                if (cancelled) return;

                setError(
                    error.response?.data?.message ||
                    error.message
                );

            } finally {
                if (!cancelled) {
                    setIsLoading(false);
                }
            }
        };

        fetchReferenceData();

        return () => {
            cancelled = true;
        };

    }, [auth, isAuthenticated]);

    return (
        <DataContext.Provider
            value={{
                departments,
                rooms,
                people,
                isLoading,
                error,
            }}
        >
            {children}
        </DataContext.Provider>
    );
};

export const useData = () => useContext(DataContext);