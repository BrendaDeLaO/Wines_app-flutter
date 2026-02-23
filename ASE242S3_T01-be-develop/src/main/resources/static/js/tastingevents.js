document.addEventListener('DOMContentLoaded', () => {
    const tbody = document.getElementById('eventsBody');
    const searchInput = document.getElementById('search-event');
    const searchBtn = document.getElementById('search-btn');
    const modal = document.getElementById('event-modal');
    const addBtn = document.getElementById('add-event-btn');
    const closeBtn = document.getElementsByClassName('close-btn')[0];
    const saveBtn = document.getElementById('save-btn');
    const modalTitle = document.getElementById('modal-title');
    const eventIdInput = document.getElementById('event-id');

    // Cargar eventos
    function loadEvents() {
        console.log('Intentando cargar eventos desde http://localhost:8085/api/tastingevents');
        fetch('http://localhost:8085/api/tastingevents')
            .then(response => {
                console.log('Respuesta recibida:', response.status, response.statusText);
                if (!response.ok) {
                    throw new Error(`Error en la API: ${response.status} - ${response.statusText}`);
                }
                return response.json();
            })
            .then(data => {
                console.log('Datos recibidos:', data);
                tbody.innerHTML = '';
                if (data.length === 0) {
                    tbody.innerHTML = '<tr><td colspan="7">No hay eventos registrados.</td></tr>';
                } else {
                    data.forEach(event => appendEventRow(event));
                }
            })
            .catch(error => {
                console.error('Error fetching events:', error);
                tbody.innerHTML = '<tr><td colspan="7">Error al cargar eventos. Verifica la consola.</td></tr>';
                // Notificación de error (nueva integración)
                showNotificationModal('Error al cargar eventos: ' + error.message, 'error');
            });
    }

    function appendEventRow(event) {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${event.id || 'N/A'}</td>
            <td>${event.eventName || 'Sin nombre'}</td>
            <td>${event.eventDate ? event.eventDate.split('T')[0] : 'Sin fecha'}</td>
            <td>${event.maxCapacity || '0'}</td>
            <td>$${event.pricePerPerson ? event.pricePerPerson.toFixed(2) : '0.00'}</td>
            <td>${event.eventDescription || 'Sin descripción'}</td>
            <td>
                <button class="btn btn-edit" data-id="${event.id}">Editar</button>
                <button class="btn btn-delete" data-id="${event.id}">Eliminar</button>
            </td>
        `;
        tbody.appendChild(row);
    }

    // Búsqueda/Filtro
    searchBtn.addEventListener('click', () => {
        const query = searchInput.value.toLowerCase();
        const rows = tbody.querySelectorAll('tr');
        let hasVisibleRows = false;
        
        rows.forEach(row => {
            const name = row.querySelector('td:nth-child(2)').textContent.toLowerCase();
            if (name.includes(query)) {
                row.style.display = '';
                hasVisibleRows = true;
            } else {
                row.style.display = 'none';
            }
        });

        if (!hasVisibleRows) {
            const noResultsRow = document.createElement('tr');
            noResultsRow.innerHTML = `<td colspan="7">No se encontraron eventos</td>`;
            tbody.appendChild(noResultsRow);
        }
    });

    // Agregar Evento
    addBtn.addEventListener('click', () => {
        console.log('Abriendo modal para agregar evento');
        modalTitle.textContent = 'Agregar Evento';
        eventIdInput.value = '';
        document.getElementById('eventName').value = '';
        document.getElementById('eventDescription').value = '';
        document.getElementById('eventDate').value = '';
        document.getElementById('maxCapacity').value = '';
        document.getElementById('pricePerPerson').value = '';
        modal.style.display = 'flex';
    });

    // Guardar/Editar Evento
    saveBtn.addEventListener('click', (e) => {
        e.preventDefault();
        console.log('Guardando evento...');
        
        const id = eventIdInput.value;
        const data = {
            eventName: document.getElementById('eventName').value.trim(),
            eventDescription: document.getElementById('eventDescription').value.trim(),
            eventDate: document.getElementById('eventDate').value,
            maxCapacity: parseInt(document.getElementById('maxCapacity').value) || 0,
            pricePerPerson: parseFloat(document.getElementById('pricePerPerson').value) || 0.0,
            state: 'Activo'
        };

        console.log('Datos a enviar:', data);

        if (!data.eventName) {
            showNotificationModal('El nombre del evento es requerido', 'error');
            return;
        }
        if (!data.eventDate) {
            showNotificationModal('La fecha del evento es requerida', 'error');
            return;
        }

        const method = id ? 'PUT' : 'POST';
        const url = id ? `http://localhost:8085/api/tastingevents/${id}` : 'http://localhost:8085/api/tastingevents';

        fetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        })
        .then(response => {
            console.log('Respuesta de guardar:', response.status, response.statusText);
            if (!response.ok) {
                throw new Error(`Error al guardar: ${response.status} - ${response.statusText}`);
            }
            return response.json();
        })
        .then(savedEvent => {
            console.log('Evento guardado exitosamente:', savedEvent);
            modal.style.display = 'none';
            loadEvents();
            // Notificación de éxito (nueva integración)
            const message = id ? 'Evento actualizado exitosamente' : 'Evento creado exitosamente';
            showNotificationModal(message);
        })
        .catch(error => {
            console.error('Error guardando:', error);
            // Notificación de error (nueva integración)
            showNotificationModal('Error al guardar: ' + error.message, 'error');
        });
    });

    // Editar/Eliminar Evento
    tbody.addEventListener('click', (e) => {
        if (e.target.classList.contains('btn-edit')) {
            const id = e.target.dataset.id;
            console.log('Editando evento con ID:', id);
            
            fetch(`http://localhost:8085/api/tastingevents/${id}`)
                .then(res => {
                    if (!res.ok) {
                        throw new Error(`Error al cargar evento: ${res.status} - ${res.statusText}`);
                    }
                    return res.json();
                })
                .then(event => {
                    console.log('Datos del evento a editar:', event);
                    modalTitle.textContent = 'Editar Evento';
                    eventIdInput.value = event.id;
                    
                    document.getElementById('eventName').value = event.eventName || '';
                    document.getElementById('eventDescription').value = event.eventDescription || '';
                    
                    if (event.eventDate) {
                        const date = new Date(event.eventDate);
                        const formattedDate = date.toISOString().split('T')[0];
                        document.getElementById('eventDate').value = formattedDate;
                    }
                    
                    document.getElementById('maxCapacity').value = event.maxCapacity || '';
                    document.getElementById('pricePerPerson').value = event.pricePerPerson || '';
                    
                    modal.style.display = 'flex';
                })
                .catch(error => {
                    console.error('Error cargando evento:', error);
                    // Notificación de error (nueva integración)
                    showNotificationModal('Error al cargar evento: ' + error.message, 'error');
                });
        } else if (e.target.classList.contains('btn-delete')) {
            const id = e.target.dataset.id;
            console.log('Eliminando evento con ID:', id);
            if (confirm('¿Estás seguro de eliminar este evento?')) {
                console.log('Enviando PATCH a http://localhost:8085/api/tastingevents/' + id + '/deactivate');
                
                fetch(`http://localhost:8085/api/tastingevents/${id}/deactivate`, { 
                    method: 'PATCH',
                    headers: {
                        'Content-Type': 'application/json'
                    }
                })
                .then(res => {
                    console.log('Respuesta del servidor - Status:', res.status);
                    if (!res.ok) {
                        throw new Error(`Error al eliminar: ${res.status} - ${res.statusText}`);
                    }
                    return res.text().then(text => text || 'OK');
                })
                .then(responseText => {
                    console.log('Respuesta del servidor:', responseText);
                    loadEvents();
                    // Notificación de éxito (nueva integración)
                    showNotificationModal('Evento eliminado correctamente');
                })
                .catch(error => {
                    console.error('Error eliminando:', error);
                    // Notificación de error (nueva integración)
                    showNotificationModal('Error al eliminar: ' + error.message, 'error');
                });
            }
        }
    });

    // Cerrar modal
    closeBtn.addEventListener('click', () => {
        modal.style.display = 'none';
    });
    
    window.addEventListener('click', (e) => {
        if (e.target === modal) {
            modal.style.display = 'none';
        }
    });

    // Propiedades y métodos para modal de notificación (nueva adición al final)
    let showNotification = false;
    let notificationMessage = '';
    let notificationType = 'success'; // 'success' o 'error'

    const notificationModal = document.getElementById('notification-modal');
    const notificationIcon = document.getElementById('notification-icon');
    const notificationTitle = document.getElementById('notification-title');
    const notificationMsg = document.getElementById('notification-message');
    const notificationCloseBtn = document.getElementById('notification-close-btn');

    function showNotificationModal(message, type = 'success') {
        notificationMessage = message;
        notificationType = type;
        showNotification = true;
        
        // Actualiza elementos
        notificationIcon.className = type === 'success' ? 'success-icon' : 'error-icon';
        notificationIcon.textContent = '✓';
        notificationTitle.className = type === 'success' ? 'success-title' : 'error-title';
        notificationTitle.textContent = type === 'success' ? 'Éxito' : 'Error';
        notificationMsg.textContent = message;
        
        notificationModal.style.display = 'flex';
        
        // Auto-cierre después de 3 segundos
        setTimeout(() => {
            closeNotification();
        }, 3000);
    }

    function closeNotification() {
        showNotification = false;
        notificationModal.style.display = 'none';
    }

    notificationCloseBtn.addEventListener('click', closeNotification);
    window.addEventListener('click', (e) => {
        if (e.target === notificationModal) {
            closeNotification();
        }
    });

    // Cargar eventos inicialmente
    loadEvents();
    // Función para búsqueda avanzada
function advancedSearch() {
    const searchTerm = document.getElementById('search-event').value;
    
    if (searchTerm.trim() === '') {
        loadEvents(); // Cargar todos si está vacío
        return;
    }
    
    fetch(`http://localhost:8085/api/tastingevents/search/name/${encodeURIComponent(searchTerm)}`)
        .then(response => {
            if (!response.ok) {
                throw new Error('Error en búsqueda');
            }
            return response.json();
        })
        .then(data => {
            const tbody = document.getElementById('eventsBody');
            tbody.innerHTML = '';
            if (data.length === 0) {
                tbody.innerHTML = '<tr><td colspan="7">No se encontraron eventos.</td></tr>';
            } else {
                data.forEach(event => appendEventRow(event));
            }
        })
        .catch(error => {
            console.error('Error en búsqueda:', error);
            showNotificationModal('Error en búsqueda: ' + error.message, 'error');
        });
}

// Modificar el evento de búsqueda existente
document.getElementById('search-btn').addEventListener('click', advancedSearch);

// También permitir búsqueda con Enter
document.getElementById('search-event').addEventListener('keypress', function(e) {
    if (e.key === 'Enter') {
        advancedSearch();
    }
});
});