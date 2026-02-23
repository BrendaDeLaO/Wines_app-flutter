document.addEventListener('DOMContentLoaded', () => {
    const customerList = document.getElementById('customers-list');
    const addCustomerBtn = document.getElementById('add-customer-btn');
    const customerModal = document.getElementById('customer-modal');
    const closeModalBtn = document.querySelector('.close-btn');
    const customerForm = document.getElementById('customer-form');
    
    const searchIdInput = document.getElementById('search-id');
    const searchStateSelect = document.getElementById('search-state');
    const searchBtn = document.getElementById('search-btn');

    // Función principal para obtener y listar clientes
    async function fetchCustomers(url = '/api/customers') {
        try {
            const response = await fetch(url);
            let customers = await response.json();
            
            customerList.innerHTML = '';
            
            // Si la respuesta es un solo objeto (búsqueda por ID), la convertimos en un array
            if (!Array.isArray(customers)) {
                customers = [customers];
            }
            
            customers.forEach(customer => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${customer.id}</td>
                    <td>${customer.name}</td>
                    <td>${customer.lastName}</td>
                    <td>${customer.phone}</td>
                    <td>${customer.email}</td>
                    <td>${customer.address}</td>
                    <td><span class="status ${customer.state.toLowerCase()}">${customer.state}</span></td>
                    <td>
                        <button class="btn btn-edit" data-id="${customer.id}">Editar</button>
                        ${customer.state === 'Activo' 
                            ? `<button class="btn btn-delete" data-id="${customer.id}">Eliminar</button>` 
                            : `<button class="btn btn-restore" data-id="${customer.id}">Restaurar</button>`
                        }
                    </td>
                `;
                customerList.appendChild(row);
            });
            
            // Asignar eventos a los botones de editar, eliminar y restaurar
            document.querySelectorAll('.btn-edit').forEach(button => {
                button.addEventListener('click', (e) => {
                    const id = e.target.dataset.id;
                    editCustomer(id);
                });
            });

            document.querySelectorAll('.btn-delete').forEach(button => {
                button.addEventListener('click', (e) => {
                    deleteLogicalCustomer(e.target.dataset.id);
                });
            });

            document.querySelectorAll('.btn-restore').forEach(button => {
                button.addEventListener('click', (e) => {
                    restoreLogicalCustomer(e.target.dataset.id);
                });
            });

        } catch (error) {
            console.error('Error al obtener los clientes:', error);
        }
    }
    
    // Nueva función: Llenar el formulario con los datos del cliente a editar
    async function editCustomer(id) {
        try {
            const response = await fetch(`/api/customers/${id}`);
            const customer = await response.json();

            // Llenar el formulario con los datos del cliente
            document.getElementById('customer-id').value = customer.id;
            document.getElementById('name').value = customer.name;
            document.getElementById('lastName').value = customer.lastName;
            document.getElementById('phone').value = customer.phone;
            document.getElementById('email').value = customer.email;
            document.getElementById('address').value = customer.address;

            document.getElementById('modal-title').textContent = 'Editar Cliente';
            customerModal.style.display = 'flex';
        } catch (error) {
            console.error('Error al obtener los datos del cliente para editar:', error);
            alert('No se pudo cargar la información del cliente.');
        }
    }

    // Funcionalidad para buscar
    searchBtn.addEventListener('click', () => {
        const id = searchIdInput.value;
        const state = searchStateSelect.value;
        
        let url = '/api/customers';
        
        if (id) {
            url = `/api/customers/${id}`;
        } else if (state) {
            url = `/api/customers/state/${state}`;
        }
        
        fetchCustomers(url);
    });

    // Lógica para el formulario de creación y edición
    customerForm.addEventListener('submit', async (event) => {
        event.preventDefault(); // Previene el envío por defecto

        const customerData = {
            id: document.getElementById('customer-id').value,
            name: document.getElementById('name').value,
            lastName: document.getElementById('lastName').value,
            phone: document.getElementById('phone').value,
            email: document.getElementById('email').value,
            address: document.getElementById('address').value
        };

        const isEditing = customerData.id !== '';
        const method = isEditing ? 'PUT' : 'POST';
        const url = isEditing ? `/api/customers/${customerData.id}` : '/api/customers';

        try {
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(customerData)
            });

            if (response.ok) {
                alert(`Cliente ${isEditing ? 'actualizado' : 'agregado'} exitosamente.`);
                customerModal.style.display = 'none'; // Cierra el modal
                fetchCustomers(); // Esto recarga la lista
            } else {
                alert('Hubo un error al procesar el cliente.');
            }
        } catch (error) {
            console.error('Error:', error);
            alert('Error al conectar con el servidor.');
        }
    });

    // Lógica para la eliminación lógica
    async function deleteLogicalCustomer(id) {
        if (confirm('¿Estás seguro de que quieres eliminar este cliente?')) {
            try {
                const response = await fetch(`/api/customers/delete/${id}`, {
                    method: 'PATCH'
                });
                if (response.ok) {
                    alert('Cliente eliminado lógicamente.');
                    fetchCustomers();
                } else {
                    alert('Error al eliminar el cliente.');
                }
            } catch (error) {
                console.error('Error:', error);
            }
        }
    }
    
    // Lógica para la restauración lógica
    async function restoreLogicalCustomer(id) {
        if (confirm('¿Estás seguro de que quieres restaurar este cliente?')) {
            try {
                const response = await fetch(`/api/customers/restore/${id}`, {
                    method: 'PATCH'
                });
                if (response.ok) {
                    alert('Cliente restaurado exitosamente.');
                    fetchCustomers();
                } else {
                    alert('Error al restaurar el cliente.');
                }
            } catch (error) {
                console.error('Error:', error);
            }
        }
    }

    // Funcionalidad para abrir y cerrar el modal
    addCustomerBtn.addEventListener('click', () => {
        customerForm.reset();
        document.getElementById('modal-title').textContent = 'Agregar Cliente';
        document.getElementById('customer-id').value = '';
        customerModal.style.display = 'flex';
    });

    closeModalBtn.addEventListener('click', () => {
        customerModal.style.display = 'none';
    });

    window.addEventListener('click', (event) => {
        if (event.target === customerModal) {
            customerModal.style.display = 'none';
        }
    });

    // Cargamos los clientes al iniciar la página
    fetchCustomers();
});