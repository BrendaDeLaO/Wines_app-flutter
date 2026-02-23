document.addEventListener('DOMContentLoaded', () => {
    const productList = document.getElementById('products-list');
    const addProductBtn = document.getElementById('add-product-btn');
    const productModal = document.getElementById('product-modal');
    const closeModalBtn = document.querySelector('.close-btn');
    const productForm = document.getElementById('product-form');

    const searchIdInput = document.getElementById('search-id');
    const searchStateSelect = document.getElementById('search-state');
    const searchBtn = document.getElementById('search-btn');

    // Función principal para obtener y listar productos
    async function fetchProducts(url = '/api/products') {
        try {
            const response = await fetch(url);
            let products = await response.json();

            productList.innerHTML = '';

            if (!Array.isArray(products)) {
                products = [products];
            }
            
            products.forEach(product => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${product.id}</td>
                    <td>${product.productName}</td>
                    <td>${product.productDescription}</td>
                    <td>${product.productCategory}</td>
                    <td>S/ ${product.price.toFixed(2)}</td>
                    <td><span class="status ${product.state.toLowerCase()}">${product.state}</span></td>
                    <td>
                        <button class="btn btn-edit" data-id="${product.id}">Editar</button>
                        ${product.state === 'Activo' 
                            ? `<button class="btn btn-delete" data-id="${product.id}">Eliminar</button>` 
                            : `<button class="btn btn-restore" data-id="${product.id}">Restaurar</button>`
                        }
                    </td>
                `;
                productList.appendChild(row);
            });
            
            document.querySelectorAll('.btn-edit').forEach(button => {
                button.addEventListener('click', (e) => {
                    const id = e.target.dataset.id;
                    editProduct(id);
                });
            });

            document.querySelectorAll('.btn-delete').forEach(button => {
                button.addEventListener('click', (e) => {
                    deleteLogicalProduct(e.target.dataset.id);
                });
            });

            document.querySelectorAll('.btn-restore').forEach(button => {
                button.addEventListener('click', (e) => {
                    restoreLogicalProduct(e.target.dataset.id);
                });
            });

        } catch (error) {
            console.error('Error al obtener los productos:', error);
        }
    }

    // Llenar el formulario con los datos del producto a editar
    async function editProduct(id) {
        try {
            const response = await fetch(`/api/products/${id}`);
            const product = await response.json();

            document.getElementById('product-id').value = product.id;
            document.getElementById('productName').value = product.productName;
            document.getElementById('productDescription').value = product.productDescription;
            document.getElementById('productCategory').value = product.productCategory;
            document.getElementById('price').value = product.price;

            document.getElementById('modal-title').textContent = 'Editar Producto';
            productModal.style.display = 'flex';
        } catch (error) {
            console.error('Error al obtener los datos del producto para editar:', error);
            alert('No se pudo cargar la información del producto.');
        }
    }

    // Funcionalidad para buscar
    searchBtn.addEventListener('click', () => {
        const id = searchIdInput.value;
        const state = searchStateSelect.value;
        
        let url = '/api/products';
        
        if (id) {
            url = `/api/products/${id}`;
        } else if (state) {
            url = `/api/products/state/${state}`;
        }
        
        fetchProducts(url);
    });

    // Lógica para el formulario de creación y edición
    productForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const productData = {
            id: document.getElementById('product-id').value,
            productName: document.getElementById('productName').value,
            productDescription: document.getElementById('productDescription').value,
            productCategory: document.getElementById('productCategory').value,
            price: document.getElementById('price').value
        };

        const isEditing = productData.id !== '';
        const method = isEditing ? 'PUT' : 'POST';
        const url = isEditing ? `/api/products/${productData.id}` : '/api/products';

        try {
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(productData)
            });

            if (response.ok) {
                alert(`Producto ${isEditing ? 'actualizado' : 'agregado'} exitosamente.`);
                productModal.style.display = 'none';
                fetchProducts();
            } else {
                alert('Hubo un error al procesar el producto.');
            }
        } catch (error) {
            console.error('Error:', error);
            alert('Error al conectar con el servidor.');
        }
    });

    // Lógica para la eliminación lógica
    async function deleteLogicalProduct(id) {
        if (confirm('¿Estás seguro de que quieres eliminar este producto?')) {
            try {
                const response = await fetch(`/api/products/delete/${id}`, {
                    method: 'PATCH'
                });
                if (response.ok) {
                    alert('Producto eliminado lógicamente.');
                    fetchProducts();
                } else {
                    alert('Error al eliminar el producto.');
                }
            } catch (error) {
                console.error('Error:', error);
            }
        }
    }
    
    // Lógica para la restauración lógica
    async function restoreLogicalProduct(id) {
        if (confirm('¿Estás seguro de que quieres restaurar este producto?')) {
            try {
                const response = await fetch(`/api/products/restore/${id}`, {
                    method: 'PATCH'
                });
                if (response.ok) {
                    alert('Producto restaurado exitosamente.');
                    fetchProducts();
                } else {
                    alert('Error al restaurar el producto.');
                }
            } catch (error) {
                console.error('Error:', error);
            }
        }
    }

    // Funcionalidad para abrir y cerrar el modal
    addProductBtn.addEventListener('click', () => {
        productForm.reset();
        document.getElementById('modal-title').textContent = 'Agregar Producto';
        document.getElementById('product-id').value = '';
        productModal.style.display = 'flex';
    });

    closeModalBtn.addEventListener('click', () => {
        productModal.style.display = 'none';
    });

    window.addEventListener('click', (event) => {
        if (event.target === productModal) {
            productModal.style.display = 'none';
        }
    });

    // Cargamos los productos al iniciar la página
    fetchProducts();
});